package com.errorcause.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ErrorCauseDtos {

    private ErrorCauseDtos() {}

    public record AnalyzeErrorRequest(
            @NotBlank(message = "Cole a mensagem de erro ou stack trace para análise.")
            String errorText,
            String environmentStack,
            String modelOverride
    ) {}

    public record ErrorDetailsDto(
            String type,
            String message,
            String file,
            String line,
            String code
    ) {}

    public record MatchedKbItemDto(
            UUID id,
            String title,
            String errorType,
            String stackTag,
            int score
    ) {}

    public record AnalyzeErrorResponse(
            UUID id,
            String rawError,
            String environmentStack,
            ErrorDetailsDto details,
            List<String> possibleReasons,
            boolean matchedFromKb,
            List<MatchedKbItemDto> matchedKnowledgeEntries,
            String matchedKbSummary,
            String corneliusResponse,
            String modelUsed,
            String engineLabel,
            boolean ollamaOnline,
            Instant createdAt
    ) {}

    public record KnowledgeEntryRequest(
            @NotBlank(message = "Título é obrigatório") String title,
            @NotBlank(message = "Tipo de erro é obrigatório") String errorType,
            String errorCode,
            @NotBlank(message = "Stack/Tecnologia é obrigatória") String stackTag,
            @NotBlank(message = "Palavras-chave são obrigatórias") String keywords,
            @NotBlank(message = "Causa conhecida é obrigatória") String rootCause,
            @NotBlank(message = "Passos de debug são obrigatórios") String debugSteps,
            @NotBlank(message = "Verificações extras são obrigatórias") String verificationChecks
    ) {}

    public record KnowledgeEntryResponse(
            UUID id,
            String title,
            String errorType,
            String errorCode,
            String stackTag,
            String keywords,
            String rootCause,
            String debugSteps,
            String verificationChecks,
            Instant createdAt
    ) {}

    public record SettingsRequest(
            @NotBlank(message = "URL do Ollama é obrigatória") String ollamaBaseUrl,
            @NotBlank(message = "Modelo Ollama é obrigatório") String ollamaModel,
            String defaultStack
    ) {}

    public record SettingsResponse(
            String ollamaBaseUrl,
            String ollamaModel,
            String defaultStack,
            boolean ollamaOnline,
            List<String> availableModels,
            String engineLabel,
            String statusMessage
    ) {}
}
