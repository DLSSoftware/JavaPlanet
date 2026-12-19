package com.example.aievaluation.controller;

import com.example.aievaluation.service.AiSystemService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lets you try the three AI systems manually before evaluating them. */
@RestController
@RequestMapping("/api/system")
public class AiSystemController {

    private final AiSystemService aiSystemService;

    public AiSystemController(AiSystemService aiSystemService) {
        this.aiSystemService = aiSystemService;
    }

    @PostMapping("/llm")
    public Map<String, String> llm(@RequestBody Map<String, String> body) {
        return Map.of("answer", aiSystemService.askLlm(body.get("question")));
    }

    @PostMapping("/rag")
    public AiSystemService.RagAnswer rag(@RequestBody Map<String, String> body) {
        return aiSystemService.askRag(body.get("question"));
    }

    @PostMapping("/agent")
    public AiSystemService.AgentAnswer agent(@RequestBody Map<String, String> body) {
        return aiSystemService.askAgent(body.get("question"));
    }
}
