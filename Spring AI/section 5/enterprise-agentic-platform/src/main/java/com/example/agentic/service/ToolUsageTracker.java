package com.example.agentic.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Remembers which tools an agent called during the current request (for the audit log)
@Component
public class ToolUsageTracker {

    private final ThreadLocal<List<String>> used = ThreadLocal.withInitial(ArrayList::new);

    public void reset() {
        used.set(new ArrayList<>());
    }

    public void add(String toolName) {
        used.get().add(toolName);
    }

    public String summary() {
        List<String> list = used.get();
        return list.isEmpty() ? "none" : String.join(", ", list);
    }

    public void clear() {
        used.remove();
    }
}
