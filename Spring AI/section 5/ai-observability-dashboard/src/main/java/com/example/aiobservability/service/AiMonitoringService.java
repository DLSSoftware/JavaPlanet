package com.example.aiobservability.service;

import com.example.aiobservability.entity.AiCallLog;
import com.example.aiobservability.repository.AiCallLogRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AiMonitoringService {

    private static final Logger log = LoggerFactory.getLogger(AiMonitoringService.class);

    private final ChatClient chatClient;
    private final AiCallLogRepository repository;
    private final MeterRegistry meterRegistry;

    public AiMonitoringService(ChatClient.Builder builder,
                               AiCallLogRepository repository,
                               MeterRegistry meterRegistry) {
        this.chatClient = builder
                .defaultSystem("You are a helpful assistant. Keep answers short and clear.")
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.repository = repository;
        this.meterRegistry = meterRegistry;
    }

    // 1. Call the model, measure latency, capture token usage, store a log row
    public AiCallLog chat(String prompt) {
        AiCallLog entry = new AiCallLog();
        entry.setUserPrompt(prompt);

        long start = System.nanoTime();
        try {
            ChatResponse response = chatClient.prompt().user(prompt).call().chatResponse();
            long latencyMs = (System.nanoTime() - start) / 1_000_000;

            Usage usage = response.getMetadata().getUsage();
            Integer input = usage == null ? null : usage.getPromptTokens();
            Integer output = usage == null ? null : usage.getCompletionTokens();
            Integer total = usage == null ? null : usage.getTotalTokens();

            entry.setAiResponse(response.getResult().getOutput().getText());
            entry.setModelName(response.getMetadata().getModel());
            entry.setInputTokens(input == null ? 0 : input);
            entry.setOutputTokens(output == null ? 0 : output);
            entry.setTotalTokens(total == null ? 0 : total);
            entry.setLatencyMs(latencyMs);
            entry.setStatus("SUCCESS");

            log.info("AI call SUCCESS model={} latencyMs={} inputTokens={} outputTokens={} totalTokens={}",
                    entry.getModelName(), latencyMs, entry.getInputTokens(),
                    entry.getOutputTokens(), entry.getTotalTokens());
            return repository.save(entry);

        } catch (Exception ex) {
            long latencyMs = (System.nanoTime() - start) / 1_000_000;
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            if (message.length() > 900) {
                message = message.substring(0, 900);
            }
            entry.setStatus("FAILED");
            entry.setErrorMessage(message);
            entry.setLatencyMs(latencyMs);
            entry.setInputTokens(0);
            entry.setOutputTokens(0);
            entry.setTotalTokens(0);
            repository.save(entry);

            log.error("AI call FAILED latencyMs={} reason={}", latencyMs, message);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI call failed: " + message);
        }
    }

    // 2. Dashboard numbers from the database
    public Map<String, Object> summary() {
        long totalCalls = repository.count();
        long success = repository.countByStatus("SUCCESS");
        long failed = repository.countByStatus("FAILED");

        Double avg = repository.averageLatency();
        Long max = repository.maxLatency();
        List<Long> latencies = repository.successLatencies();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalCalls", totalCalls);
        map.put("successCalls", success);
        map.put("failedCalls", failed);
        map.put("successRatePercent", totalCalls == 0 ? 0.0 : Math.round(success * 10000.0 / totalCalls) / 100.0);
        map.put("averageLatencyMs", avg == null ? 0 : Math.round(avg));
        map.put("p95LatencyMs", percentile(latencies, 95));
        map.put("maxLatencyMs", max == null ? 0 : max);
        map.put("totalInputTokens", value(repository.totalInputTokens()));
        map.put("totalOutputTokens", value(repository.totalOutputTokens()));
        map.put("totalTokens", value(repository.totalTokens()));
        return map;
    }

    public List<AiCallLog> recentCalls() {
        return repository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<AiCallLog> slowestCalls() {
        return repository.findTop5ByStatusOrderByLatencyMsDesc("SUCCESS");
    }

    public List<AiCallLog> failedCalls() {
        return repository.findByStatusOrderByCreatedAtDesc("FAILED");
    }

    public List<Map<String, Object>> modelStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : repository.modelStatistics()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("model", row[0]);
            map.put("calls", row[1]);
            map.put("totalTokens", row[2] == null ? 0 : row[2]);
            map.put("averageLatencyMs", row[3] == null ? 0 : Math.round(((Number) row[3]).doubleValue()));
            result.add(map);
        }
        return result;
    }

    // 3. Live Micrometer metrics recorded automatically by Spring AI
    public Map<String, Object> micrometerMetrics() {
        Map<String, Object> map = new LinkedHashMap<>();

        for (String type : List.of("input", "output", "total")) {
            double sum = meterRegistry.find("gen_ai.client.token.usage")
                    .tag("gen_ai.token.type", type)
                    .counters().stream()
                    .mapToDouble(Counter::count)
                    .sum();
            map.put(type + "Tokens", (long) sum);
        }

        long modelCalls = 0;
        double totalMs = 0;
        for (Timer timer : meterRegistry.find("gen_ai.client.operation").timers()) {
            modelCalls += timer.count();
            totalMs += timer.totalTime(TimeUnit.MILLISECONDS);
        }
        map.put("modelCalls", modelCalls);
        map.put("averageModelTimeMs", modelCalls == 0 ? 0 : Math.round(totalMs / modelCalls));
        return map;
    }

    private long value(Long number) {
        return number == null ? 0 : number;
    }

    private long percentile(List<Long> sortedValues, int percent) {
        if (sortedValues.isEmpty()) {
            return 0;
        }
        int index = (int) Math.ceil(percent / 100.0 * sortedValues.size()) - 1;
        return sortedValues.get(Math.max(index, 0));
    }
}
