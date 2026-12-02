package com.errorcause.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OllamaCorneliusService {

    private final ObjectMapper objectMapper;
    private final String defaultBaseUrl;
    private final String defaultModel;
    private final int timeoutSeconds;
    private final HttpClient httpClient;

    public OllamaCorneliusService(
            ObjectMapper objectMapper,
            @Value("${errorcause.ollama.base-url:http://localhost:11434}") String defaultBaseUrl,
            @Value("${errorcause.ollama.default-model:llama3.2:latest}") String defaultModel,
            @Value("${errorcause.ollama.timeout-seconds:120}") int timeoutSeconds) {
        this.objectMapper = objectMapper;
        this.defaultBaseUrl = trimTrailingSlash(defaultBaseUrl);
        this.defaultModel = defaultModel;
        this.timeoutSeconds = timeoutSeconds;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public record CorneliusResult(
            String responseText,
            String modelUsed,
            boolean ollamaOnline,
            String engineLabel
    ) {}

    public record OllamaStatus(
            boolean online,
            String baseUrl,
            String activeModel,
            List<String> availableModels,
            String engineName,
            String statusMessage
    ) {}

    public CorneliusResult askCornelius(String prompt, String customBaseUrl, String customModel) {
        String baseUrl = (customBaseUrl != null && !customBaseUrl.isBlank())
                ? trimTrailingSlash(customBaseUrl)
                : defaultBaseUrl;
        String model = (customModel != null && !customModel.isBlank())
                ? customModel.trim()
                : defaultModel;

        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", model);
            payload.put("prompt", prompt);
            payload.put("stream", false);
            payload.put("options", Map.of(
                    "temperature", 0.2,
                    "top_p", 0.9,
                    "num_predict", 550,
                    "num_ctx", 2048
            ));

            String bodyJson = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/generate"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = objectMapper.readTree(response.body());
                String text = root.path("response").asText("").trim();
                if (!text.isBlank()) {
                    return new CorneliusResult(text, model, true, CorneliusPromptBuilder.ENGINE_LABEL);
                }
            }

            String errBody = response.body() != null && response.body().length() > 300
                    ? response.body().substring(0, 300)
                    : response.body();

            return new CorneliusResult(
                    buildOfflineFallback(baseUrl, model, "HTTP " + response.statusCode() + " - " + errBody),
                    model,
                    false,
                    CorneliusPromptBuilder.ENGINE_LABEL
            );
        } catch (Exception ex) {
            return new CorneliusResult(
                    buildOfflineFallback(baseUrl, model, ex.getMessage()),
                    model,
                    false,
                    CorneliusPromptBuilder.ENGINE_LABEL
            );
        }
    }

    public OllamaStatus checkStatus(String customBaseUrl, String customModel) {
        String baseUrl = (customBaseUrl != null && !customBaseUrl.isBlank())
                ? trimTrailingSlash(customBaseUrl)
                : defaultBaseUrl;
        String model = (customModel != null && !customModel.isBlank())
                ? customModel.trim()
                : defaultModel;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/tags"))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                List<String> models = new ArrayList<>();
                JsonNode modelsNode = root.path("models");
                if (modelsNode.isArray()) {
                    for (JsonNode m : modelsNode) {
                        String name = m.path("name").asText("");
                        if (!name.isBlank()) {
                            models.add(name);
                        }
                    }
                }
                return new OllamaStatus(
                        true,
                        baseUrl,
                        model,
                        models,
                        CorneliusPromptBuilder.ENGINE_LABEL,
                        "Cornelius operando via Ollama local (" + models.size() + " modelo(s) disponível(is))."
                );
            }
            return new OllamaStatus(
                    false,
                    baseUrl,
                    model,
                    List.of(),
                    CorneliusPromptBuilder.ENGINE_LABEL,
                    "Ollama respondeu com status HTTP " + response.statusCode()
            );
        } catch (Exception ex) {
            return new OllamaStatus(
                    false,
                    baseUrl,
                    model,
                    List.of(),
                    CorneliusPromptBuilder.ENGINE_LABEL,
                    "Não foi possível conectar ao Ollama local em " + baseUrl + ". Verifique se o serviço está em execução."
            );
        }
    }

    private String buildOfflineFallback(String baseUrl, String model, String technicalReason) {
        return """
                - **Resumo do erro:** O Cornelius não conseguiu se comunicar com o motor LLM local (Ollama) para gerar o diagnóstico completo neste momento.
                - **Causa provável:** Análise de conectividade local — o serviço Ollama em `%s` com o modelo `%s` não respondeu (%s).
                - **Como debugar e resolver:**
                  1. Verifique se o Ollama está aberto e rodando localmente (`ollama serve` ou ícone do Ollama na bandeja do sistema).
                  2. Confirme se o modelo configurado está baixado executando `ollama list` e, se necessário, `ollama pull %s`.
                  3. Ajuste a URL ou o modelo na aba **Configurações** e envie o erro novamente.
                - **O que verificar se persistir:** Teste `curl %s/api/tags` no terminal para validar se a API do Ollama está acessível na porta local.
                """.formatted(baseUrl, model, technicalReason, model, baseUrl);
    }

    private String trimTrailingSlash(String url) {
        if (url == null) return "http://localhost:11434";
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
