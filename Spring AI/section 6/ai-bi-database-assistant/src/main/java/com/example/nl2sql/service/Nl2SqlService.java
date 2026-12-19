package com.example.nl2sql.service;

import com.example.nl2sql.dto.AskResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Service
public class Nl2SqlService {

    private final ChatClient chatClient;
    private final SchemaService schemaService;
    private final SqlGuard guard;
    private final JdbcTemplate logJdbc;      // normal template, used only for the query_log table
    private final JdbcTemplate queryJdbc;    // limited template for generated SQL: max rows and timeout
    private final TransactionTemplate readOnlyTx;
    private final ObjectMapper mapper;
    private final int maxRows;

    public Nl2SqlService(ChatClient.Builder builder,
                         SchemaService schemaService,
                         SqlGuard guard,
                         JdbcTemplate logJdbc,
                         DataSource dataSource,
                         PlatformTransactionManager txManager,
                         ObjectMapper mapper,
                         @Value("${app.sql.max-rows}") int maxRows,
                         @Value("${app.sql.timeout-seconds}") int timeoutSeconds) {
        this.chatClient = builder.build();
        this.schemaService = schemaService;
        this.guard = guard;
        this.logJdbc = logJdbc;
        this.mapper = mapper;
        this.maxRows = maxRows;

        this.queryJdbc = new JdbcTemplate(dataSource);
        this.queryJdbc.setMaxRows(maxRows);
        this.queryJdbc.setQueryTimeout(timeoutSeconds);

        this.readOnlyTx = new TransactionTemplate(txManager);
        this.readOnlyTx.setReadOnly(true);
        this.readOnlyTx.setTimeout(timeoutSeconds);
    }

    /**
     * Question -> SQL -> guard -> (read-only execution) -> optional summary.
     * execute=false only generates and validates the SQL (preview).
     */
    public AskResponse ask(String question, boolean summarize, boolean execute) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question is required");
        }
        if (question.length() > 500) {
            throw new IllegalArgumentException("question must be at most 500 characters");
        }

        long start = System.currentTimeMillis();
        String sql = null;
        String status = "FAILED";
        String error = null;
        String summary = null;
        List<Map<String, Object>> rows = List.of();

        try {
            sql = guard.validate(generateSql(question), schemaService.allowedTables());

            if (execute) {
                try {
                    rows = run(sql);
                } catch (DataAccessException ex) {
                    // one self-correction attempt: give the database error back to the model
                    sql = guard.validate(repairSql(question, sql, rootMessage(ex)), schemaService.allowedTables());
                    rows = run(sql);
                }
                if (summarize && !rows.isEmpty()) {
                    summary = summarize(question, rows);
                }
                status = "SUCCESS";
            } else {
                status = "PREVIEW";
            }
        } catch (SqlGuard.UnsafeSqlException e) {
            status = "BLOCKED";
            error = e.getMessage();
        } catch (Exception e) {
            status = "FAILED";
            error = shorten(rootMessage(e));
        }

        long latency = System.currentTimeMillis() - start;
        List<String> columns = rows.isEmpty() ? List.of() : List.copyOf(rows.get(0).keySet());
        log(question, sql, status, rows.size(), latency, error);
        return new AskResponse(question, sql, status, columns, rows, rows.size(), summary, error, latency);
    }

    public List<Map<String, Object>> history() {
        return logJdbc.queryForList("SELECT id, question, generated_sql, status, row_count, latency_ms, error_message, created_at "
                + "FROM query_log ORDER BY id DESC LIMIT 20");
    }

    // ---------------------------------------------------------------- model calls

    private String generateSql(String question) {
        return chatClient.prompt()
                .messages(new SystemMessage(systemPrompt()), new UserMessage(question))
                .call()
                .content();
    }

    private String repairSql(String question, String failedSql, String dbError) {
        return chatClient.prompt()
                .messages(new SystemMessage(systemPrompt()),
                        new UserMessage(question),
                        new AssistantMessage(failedSql),
                        new UserMessage("That SQL failed with this MySQL error: " + dbError
                                + ". Return only the corrected SELECT statement."))
                .call()
                .content();
    }

    private String summarize(String question, List<Map<String, Object>> rows) {
        String data;
        try {
            data = mapper.writeValueAsString(rows.size() > 20 ? rows.subList(0, 20) : rows);
        } catch (Exception e) {
            data = rows.toString();
        }
        return chatClient.prompt()
                .messages(new SystemMessage("You are a business analyst. Answer the question in at most three short sentences "
                                + "using only the data given. Do not invent numbers."),
                        new UserMessage("Question: " + question + "\nData (JSON rows): " + data))
                .call()
                .content();
    }

    /** Schema injection: the real tables, columns, keys and value hints go into the system prompt. */
    private String systemPrompt() {
        return "You are a MySQL 8 expert who converts business questions into SQL.\n"
                + "Rules:\n"
                + "1. Return ONLY one SELECT statement. No explanation, no markdown, no comments.\n"
                + "2. Use only the tables and columns in the schema below.\n"
                + "3. Never change data. Always add a LIMIT of at most " + maxRows + ".\n"
                + "4. If the question cannot be answered with this schema, return exactly: SELECT 'CANNOT_ANSWER' AS message\n\n"
                + "DATABASE SCHEMA:\n" + schemaService.schemaText()
                + "BUSINESS NOTES:\n" + schemaService.businessNotes() + "\n";
    }

    // ---------------------------------------------------------------- safe execution

    private List<Map<String, Object>> run(String sql) {
        return readOnlyTx.execute(status -> queryJdbc.queryForList(sql));
    }

    private void log(String question, String sql, String status, int rowCount, long latency, String error) {
        try {
            logJdbc.update("INSERT INTO query_log (question, generated_sql, status, row_count, latency_ms, error_message) "
                    + "VALUES (?,?,?,?,?,?)", question, sql, status, rowCount, latency, error);
        } catch (Exception ignored) {
            // logging must never break the answer
        }
    }

    private String rootMessage(Throwable t) {
        Throwable root = t;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
    }

    private String shorten(String s) {
        return s.length() > 900 ? s.substring(0, 900) : s;
    }
}
