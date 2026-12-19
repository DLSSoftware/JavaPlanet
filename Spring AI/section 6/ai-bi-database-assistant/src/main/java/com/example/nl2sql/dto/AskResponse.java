package com.example.nl2sql.dto;

import java.util.List;
import java.util.Map;

/** status is SUCCESS, PREVIEW, BLOCKED (rejected by the safety guard) or FAILED. */
public record AskResponse(String question,
                          String sql,
                          String status,
                          List<String> columns,
                          List<Map<String, Object>> rows,
                          int rowCount,
                          String summary,
                          String error,
                          long latencyMs) { }
