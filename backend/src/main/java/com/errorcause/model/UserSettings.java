package com.errorcause.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_settings")
public class UserSettings {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "ollama_base_url", nullable = false, length = 255)
    private String ollamaBaseUrl = "http://localhost:11434";

    @Column(name = "ollama_model", nullable = false, length = 120)
    private String ollamaModel = "llama3.2:latest";

    @Column(name = "default_stack", length = 180)
    private String defaultStack = "Java / Spring Boot / React / PostgreSQL";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getOllamaBaseUrl() { return ollamaBaseUrl; }
    public void setOllamaBaseUrl(String ollamaBaseUrl) { this.ollamaBaseUrl = ollamaBaseUrl; }

    public String getOllamaModel() { return ollamaModel; }
    public void setOllamaModel(String ollamaModel) { this.ollamaModel = ollamaModel; }

    public String getDefaultStack() { return defaultStack; }
    public void setDefaultStack(String defaultStack) { this.defaultStack = defaultStack; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
