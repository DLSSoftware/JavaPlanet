package com.example.chat.dto;

import java.util.List;

public record ChatRequest(List<Msg> messages) {

    /** role is "user" or "assistant" */
    public record Msg(String role, String content) { }
}
