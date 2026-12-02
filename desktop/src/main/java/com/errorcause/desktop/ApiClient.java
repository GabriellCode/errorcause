package com.errorcause.desktop;

import com.errorcause.desktop.DesktopModels.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApiClient {

    private String baseUrl;
    private String jwtToken;
    private UserInfo currentUser;
    private final HttpClient http;
    private final ObjectMapper mapper;

    public ApiClient() {
        String envUrl = System.getenv("ERRORCAUSE_API_URL");
        this.baseUrl = (envUrl != null && !envUrl.isBlank()) ? envUrl : "http://localhost:8085/api";
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper();
    }

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.isBlank()) {
            this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        }
    }

    public UserInfo getCurrentUser() { return currentUser; }
    public boolean isAuthenticated() { return jwtToken != null && !jwtToken.isBlank(); }

    public void clearSession() {
        this.jwtToken = null;
        this.currentUser = null;
    }

    public AuthResponse login(String email, String password) throws Exception {
        Map<String, Object> body = Map.of("email", email, "password", password, "clientType", "DESKTOP");
        String json = send("POST", "/auth/login", body, false);
        AuthResponse res = mapper.readValue(json, AuthResponse.class);
        this.jwtToken = res.token();
        this.currentUser = res.user();
        return res;
    }

    public AuthResponse register(String name, String email, String password) throws Exception {
        Map<String, Object> body = Map.of("name", name, "email", email, "password", password, "clientType", "DESKTOP");
        String json = send("POST", "/auth/register", body, false);
        AuthResponse res = mapper.readValue(json, AuthResponse.class);
        this.jwtToken = res.token();
        this.currentUser = res.user();
        return res;
    }

    public void logout() {
        try {
            if (isAuthenticated()) {
                send("POST", "/auth/logout", null, true);
            }
        } catch (Exception ignored) {
        } finally {
            clearSession();
        }
    }

    public void logoutAll() throws Exception {
        send("POST", "/auth/logout-all", null, true);
        clearSession();
    }

    public AnalyzeErrorResponse analyzeError(String errorText, String environmentStack) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("errorText", errorText);
        body.put("environmentStack", environmentStack == null ? "" : environmentStack);
        String json = send("POST", "/errors/analyze", body, true);
        return mapper.readValue(json, AnalyzeErrorResponse.class);
    }

    public List<AnalyzeErrorResponse> getHistory() throws Exception {
        String json = send("GET", "/errors/history", null, true);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public void deleteHistory(String id) throws Exception {
        send("DELETE", "/errors/history/" + id, null, true);
    }

    public List<KnowledgeEntry> getKnowledgeBase() throws Exception {
        String json = send("GET", "/knowledge-base", null, true);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    public KnowledgeEntry createKnowledgeEntry(Map<String, Object> payload) throws Exception {
        String json = send("POST", "/knowledge-base", payload, true);
        return mapper.readValue(json, KnowledgeEntry.class);
    }

    public SettingsResponse getSettings() throws Exception {
        String json = send("GET", "/settings", null, true);
        return mapper.readValue(json, SettingsResponse.class);
    }

    public SettingsResponse updateSettings(String ollamaBaseUrl, String ollamaModel, String defaultStack) throws Exception {
        Map<String, Object> body = Map.of(
                "ollamaBaseUrl", ollamaBaseUrl,
                "ollamaModel", ollamaModel,
                "defaultStack", defaultStack == null ? "" : defaultStack
        );
        String json = send("PUT", "/settings", body, true);
        return mapper.readValue(json, SettingsResponse.class);
    }

    public List<SessionInfo> getSessions() throws Exception {
        String json = send("GET", "/auth/sessions", null, true);
        return mapper.readValue(json, new TypeReference<>() {});
    }

    private String send(String method, String path, Object payload, boolean auth) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(250))
                .header("Content-Type", "application/json")
                .header("X-Client-Type", "DESKTOP");

        if (auth && jwtToken != null) {
            builder.header("Authorization", "Bearer " + jwtToken);
        }

        HttpRequest.BodyPublisher publisher = payload != null
                ? HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload))
                : HttpRequest.BodyPublishers.noBody();

        switch (method) {
            case "POST" -> builder.POST(publisher);
            case "PUT" -> builder.PUT(publisher);
            case "DELETE" -> builder.DELETE();
            default -> builder.GET();
        }

        HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        }

        String msg = "Erro HTTP " + response.statusCode();
        try {
            JsonNode node = mapper.readTree(response.body());
            if (node.has("error")) {
                msg = node.get("error").asText();
            }
        } catch (Exception ignored) {
        }
        throw new RuntimeException(msg);
    }
}
