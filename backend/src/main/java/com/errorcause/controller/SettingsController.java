package com.errorcause.controller;

import com.errorcause.dto.ErrorCauseDtos.SettingsRequest;
import com.errorcause.dto.ErrorCauseDtos.SettingsResponse;
import com.errorcause.model.UserSettings;
import com.errorcause.repository.UserSettingsRepository;
import com.errorcause.security.AuthenticatedUser;
import com.errorcause.service.OllamaCorneliusService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final UserSettingsRepository settingsRepository;
    private final OllamaCorneliusService ollamaService;
    private final String defaultOllamaUrl;
    private final String defaultOllamaModel;

    public SettingsController(
            UserSettingsRepository settingsRepository,
            OllamaCorneliusService ollamaService,
            @Value("${errorcause.ollama.base-url}") String defaultOllamaUrl,
            @Value("${errorcause.ollama.default-model}") String defaultOllamaModel) {
        this.settingsRepository = settingsRepository;
        this.ollamaService = ollamaService;
        this.defaultOllamaUrl = defaultOllamaUrl;
        this.defaultOllamaModel = defaultOllamaModel;
    }

    @GetMapping
    public ResponseEntity<SettingsResponse> getSettings(@AuthenticationPrincipal AuthenticatedUser principal) {
        UserSettings settings = settingsRepository.findById(principal.getId())
                .orElseGet(() -> createDefault(principal));
        return ResponseEntity.ok(buildResponse(settings));
    }

    @PutMapping
    public ResponseEntity<SettingsResponse> updateSettings(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody SettingsRequest request) {
        UserSettings settings = settingsRepository.findById(principal.getId())
                .orElseGet(() -> createDefault(principal));
        settings.setOllamaBaseUrl(request.ollamaBaseUrl().trim());
        settings.setOllamaModel(request.ollamaModel().trim());
        settings.setDefaultStack(request.defaultStack() != null ? request.defaultStack().trim() : "");
        settings = settingsRepository.save(settings);
        return ResponseEntity.ok(buildResponse(settings));
    }

    private UserSettings createDefault(AuthenticatedUser principal) {
        UserSettings s = new UserSettings();
        s.setUserId(principal.getId());
        s.setOllamaBaseUrl(defaultOllamaUrl);
        s.setOllamaModel(defaultOllamaModel);
        s.setDefaultStack("Java / Spring Boot / React / PostgreSQL");
        return settingsRepository.save(s);
    }

    private SettingsResponse buildResponse(UserSettings s) {
        OllamaCorneliusService.OllamaStatus status = ollamaService.checkStatus(s.getOllamaBaseUrl(), s.getOllamaModel());
        return new SettingsResponse(
                s.getOllamaBaseUrl(),
                s.getOllamaModel(),
                s.getDefaultStack(),
                status.online(),
                status.availableModels(),
                status.engineName(),
                status.statusMessage()
        );
    }
}
