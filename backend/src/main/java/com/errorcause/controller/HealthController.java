package com.errorcause.controller;

import com.errorcause.service.CorneliusPromptBuilder;
import com.errorcause.service.OllamaCorneliusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final OllamaCorneliusService ollamaService;

    public HealthController(OllamaCorneliusService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        OllamaCorneliusService.OllamaStatus ollama = ollamaService.checkStatus(null, null);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("application", "ErrorCause API");
        body.put("engine", CorneliusPromptBuilder.ENGINE_LABEL);
        body.put("corneliusActive", true);
        body.put("ollamaOnline", ollama.online());
        body.put("ollamaModel", ollama.activeModel());
        body.put("availableModels", ollama.availableModels());
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }
}
