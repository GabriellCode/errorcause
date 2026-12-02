package com.errorcause.desktop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

public final class DesktopModels {

    private DesktopModels() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserInfo(String id, String name, String email, String role, String currentJti) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AuthResponse(String token, String jti, String expiresAt, UserInfo user) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ErrorDetails(String type, String message, String file, String line, String code) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AnalyzeErrorResponse(
            String id,
            String rawError,
            String environmentStack,
            ErrorDetails details,
            List<String> possibleReasons,
            boolean matchedFromKb,
            String matchedKbSummary,
            String corneliusResponse,
            String modelUsed,
            String engineLabel,
            boolean ollamaOnline,
            String createdAt
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record KnowledgeEntry(
            String id,
            String title,
            String errorType,
            String errorCode,
            String stackTag,
            String keywords,
            String rootCause,
            String debugSteps,
            String verificationChecks,
            String createdAt
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SettingsResponse(
            String ollamaBaseUrl,
            String ollamaModel,
            String defaultStack,
            boolean ollamaOnline,
            List<String> availableModels,
            String engineLabel,
            String statusMessage
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SessionInfo(
            String jti,
            String clientType,
            String issuedAt,
            String expiresAt,
            boolean current
    ) {}
}
