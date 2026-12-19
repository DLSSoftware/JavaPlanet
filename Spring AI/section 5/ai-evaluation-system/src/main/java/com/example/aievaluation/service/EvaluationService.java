package com.example.aievaluation.service;

import com.example.aievaluation.entity.EvaluationRun;
import com.example.aievaluation.entity.TestCase;
import com.example.aievaluation.entity.TestResult;
import com.example.aievaluation.repository.EvaluationRunRepository;
import com.example.aievaluation.repository.TestCaseRepository;
import com.example.aievaluation.repository.TestResultRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EvaluationService {

    /** Structured verdict returned by the AI judge. */
    public record JudgeVerdict(int correctnessScore, int faithfulnessScore, String reason) {
    }

    private static final String JUDGE_SYSTEM = """
            You are a strict quality evaluator for AI answers.
            Compare the ACTUAL ANSWER with the EXPECTED ANSWER and return a verdict.
            correctnessScore is an integer from 0 to 100. 100 means the actual answer has the same meaning and facts as the expected answer. 0 means it is wrong or unrelated.
            faithfulnessScore is an integer from 0 to 100. 100 means every claim in the actual answer is supported by the CONTEXT USED. 0 means it contradicts or invents facts. If the context is (no context), return 100.
            reason is one short sentence explaining the scores.
            """;

    private static final String JUDGE_USER = """
            QUESTION:
            {question}

            EXPECTED ANSWER:
            {expected}

            ACTUAL ANSWER:
            {actual}

            CONTEXT USED:
            {context}
            """;

    private final ChatClient chatClient;
    private final AiSystemService aiSystemService;
    private final TestCaseRepository testCaseRepository;
    private final EvaluationRunRepository runRepository;
    private final TestResultRepository resultRepository;
    private final int passScore;
    private final int minKeywordScore;
    private final double regressionTolerance;

    public EvaluationService(ChatClient.Builder chatClientBuilder,
                             AiSystemService aiSystemService,
                             TestCaseRepository testCaseRepository,
                             EvaluationRunRepository runRepository,
                             TestResultRepository resultRepository,
                             @Value("${evaluation.pass-score:70}") int passScore,
                             @Value("${evaluation.min-keyword-score:50}") int minKeywordScore,
                             @Value("${evaluation.regression-tolerance:5}") double regressionTolerance) {
        this.chatClient = chatClientBuilder.build();
        this.aiSystemService = aiSystemService;
        this.testCaseRepository = testCaseRepository;
        this.runRepository = runRepository;
        this.resultRepository = resultRepository;
        this.passScore = passScore;
        this.minKeywordScore = minKeywordScore;
        this.regressionTolerance = regressionTolerance;
    }

    /** Runs all test cases of the given scope (ALL, LLM, RAG or AGENT) one after another. */
    public synchronized EvaluationRun run(String type) {
        String scope = (type == null || type.isBlank()) ? "ALL" : type.trim().toUpperCase();
        List<TestCase> cases;
        if ("ALL".equals(scope)) {
            cases = testCaseRepository.findAll();
        } else if (Set.of("LLM", "RAG", "AGENT").contains(scope)) {
            cases = testCaseRepository.findByType(scope);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type must be ALL, LLM, RAG or AGENT");
        }
        if (cases.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No test cases found for scope " + scope);
        }

        EvaluationRun run = new EvaluationRun();
        run.setScope(scope);
        run.setStatus("RUNNING");
        run.setStartedAt(LocalDateTime.now());
        run = runRepository.save(run);
        Long runId = run.getId();

        List<TestResult> results = new ArrayList<>();
        for (TestCase testCase : cases) {
            results.add(evaluateCase(runId, testCase));
        }
        resultRepository.saveAll(results);

        int passed = (int) results.stream().filter(TestResult::isPassed).count();
        double passRate = round(passed * 100.0 / results.size());
        run.setTotalTests(results.size());
        run.setPassedTests(passed);
        run.setFailedTests(results.size() - passed);
        run.setPassRate(passRate);
        run.setAvgCorrectness(round(results.stream().mapToInt(TestResult::getCorrectnessScore).average().orElse(0)));
        run.setAvgLatencyMs(Math.round(results.stream().mapToLong(TestResult::getLatencyMs).average().orElse(0)));
        run.setFinishedAt(LocalDateTime.now());

        // Regression detection against the previous run of the same scope.
        EvaluationRun previous = runRepository
                .findFirstByScopeAndIdLessThanOrderByIdDesc(scope, runId).orElse(null);
        if (previous == null) {
            run.setStatus("BASELINE");
        } else {
            run.setPreviousPassRate(previous.getPassRate());
            run.setStatus(previous.getPassRate() - passRate > regressionTolerance ? "REGRESSION" : "STABLE");
        }
        return runRepository.save(run);
    }

    public List<EvaluationRun> runs() {
        return runRepository.findAllByOrderByIdDesc();
    }

    public EvaluationRun getRun(Long id) {
        return runRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Run not found: " + id));
    }

    public List<TestResult> results(Long runId) {
        getRun(runId);
        return resultRepository.findByRunId(runId);
    }

    public List<TestResult> failures(Long runId) {
        getRun(runId);
        return resultRepository.findByRunIdAndPassedFalse(runId);
    }

    /** Percentage (0-100) of the expected keywords that appear in the answer; blank keywords score 100. */
    static int keywordScore(String answer, String expectedKeywords) {
        if (expectedKeywords == null || expectedKeywords.isBlank()) {
            return 100;
        }
        String lowerAnswer = answer == null ? "" : answer.toLowerCase();
        String[] keywords = expectedKeywords.split(",");
        int total = 0;
        int found = 0;
        for (String keyword : keywords) {
            String k = keyword.trim().toLowerCase();
            if (k.isEmpty()) {
                continue;
            }
            total++;
            if (lowerAnswer.contains(k)) {
                found++;
            }
        }
        return total == 0 ? 100 : (found * 100) / total;
    }

    private TestResult evaluateCase(Long runId, TestCase testCase) {
        TestResult result = new TestResult();
        result.setRunId(runId);
        result.setTestCaseId(testCase.getId());
        result.setTestName(testCase.getName());
        result.setType(testCase.getType());
        List<String> failures = new ArrayList<>();
        long start = System.currentTimeMillis();
        try {
            String answer;
            String context = "(no context)";

            if ("RAG".equals(testCase.getType())) {
                AiSystemService.RagAnswer rag = aiSystemService.askRag(testCase.getQuestion());
                answer = rag.answer();
                context = rag.context();
                boolean hit = isBlank(testCase.getExpectedSource())
                        || rag.retrievedTitles().contains(testCase.getExpectedSource());
                result.setRetrievalHit(hit);
                if (!hit) {
                    failures.add("expected source '" + testCase.getExpectedSource()
                            + "' was not retrieved (retrieved: " + rag.retrievedTitles() + ")");
                }
            } else if ("AGENT".equals(testCase.getType())) {
                AiSystemService.AgentAnswer agent = aiSystemService.askAgent(testCase.getQuestion());
                answer = agent.answer();
                boolean hit = isBlank(testCase.getExpectedTool())
                        || agent.toolCalls().contains(testCase.getExpectedTool());
                result.setToolHit(hit);
                if (!hit) {
                    failures.add("expected tool '" + testCase.getExpectedTool()
                            + "' was not called (called: " + agent.toolCalls() + ")");
                }
            } else {
                answer = aiSystemService.askLlm(testCase.getQuestion());
            }

            result.setLatencyMs(System.currentTimeMillis() - start);
            result.setActualAnswer(answer);

            int keywordScore = keywordScore(answer, testCase.getExpectedKeywords());
            result.setKeywordScore(keywordScore);

            JudgeVerdict verdict = judge(testCase.getQuestion(), testCase.getExpectedAnswer(), answer, context);
            result.setCorrectnessScore(verdict.correctnessScore());
            result.setFaithfulnessScore(verdict.faithfulnessScore());

            if (verdict.correctnessScore() < passScore) {
                failures.add("correctness " + verdict.correctnessScore() + " is below " + passScore);
            }
            if (!"AGENT".equals(testCase.getType()) && keywordScore < minKeywordScore) {
                failures.add("keyword score " + keywordScore + " is below " + minKeywordScore);
            }
            if ("RAG".equals(testCase.getType()) && verdict.faithfulnessScore() < passScore) {
                failures.add("faithfulness " + verdict.faithfulnessScore() + " is below " + passScore);
            }

            result.setPassed(failures.isEmpty());
            result.setReason(verdict.reason()
                    + (failures.isEmpty() ? "" : " | Failed checks: " + String.join("; ", failures)));
        } catch (Exception ex) {
            result.setLatencyMs(System.currentTimeMillis() - start);
            result.setPassed(false);
            result.setReason("ERROR: " + ex.getMessage());
        }
        return result;
    }

    private JudgeVerdict judge(String question, String expected, String actual, String context) {
        JudgeVerdict verdict = chatClient.prompt()
                .system(JUDGE_SYSTEM)
                .user(u -> u.text(JUDGE_USER)
                        .param("question", question)
                        .param("expected", expected)
                        .param("actual", actual)
                        .param("context", context))
                .call()
                .entity(JudgeVerdict.class);
        if (verdict == null) {
            throw new IllegalStateException("The AI judge returned no verdict");
        }
        return verdict;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
