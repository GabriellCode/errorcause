package com.errorcause.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "error_analyses", indexes = {
    @Index(name = "idx_error_analyses_user_created", columnList = "user_id, created_at")
})
public class ErrorAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "raw_error", nullable = false, columnDefinition = "TEXT")
    private String rawError;

    @Column(name = "environment_stack", length = 200)
    private String environmentStack;

    @Column(name = "parsed_type", length = 180)
    private String parsedType;

    @Column(name = "parsed_message", columnDefinition = "TEXT")
    private String parsedMessage;

    @Column(name = "parsed_file", length = 260)
    private String parsedFile;

    @Column(name = "parsed_line", length = 40)
    private String parsedLine;

    @Column(name = "parsed_code", length = 80)
    private String parsedCode;

    @Column(name = "possible_reasons", columnDefinition = "TEXT")
    private String possibleReasons;

    @Column(name = "matched_kb_summary", columnDefinition = "TEXT")
    private String matchedKbSummary;

    @Column(name = "matched_from_kb", nullable = false)
    private boolean matchedFromKb = false;

    @Column(name = "cornelius_response", nullable = false, columnDefinition = "TEXT")
    private String corneliusResponse;

    @Column(name = "model_used", length = 120)
    private String modelUsed;

    @Column(name = "engine_label", nullable = false, length = 120)
    private String engineLabel = "Cornelius AI (via Ollama Local)";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getRawError() { return rawError; }
    public void setRawError(String rawError) { this.rawError = rawError; }

    public String getEnvironmentStack() { return environmentStack; }
    public void setEnvironmentStack(String environmentStack) { this.environmentStack = environmentStack; }

    public String getParsedType() { return parsedType; }
    public void setParsedType(String parsedType) { this.parsedType = parsedType; }

    public String getParsedMessage() { return parsedMessage; }
    public void setParsedMessage(String parsedMessage) { this.parsedMessage = parsedMessage; }

    public String getParsedFile() { return parsedFile; }
    public void setParsedFile(String parsedFile) { this.parsedFile = parsedFile; }

    public String getParsedLine() { return parsedLine; }
    public void setParsedLine(String parsedLine) { this.parsedLine = parsedLine; }

    public String getParsedCode() { return parsedCode; }
    public void setParsedCode(String parsedCode) { this.parsedCode = parsedCode; }

    public String getPossibleReasons() { return possibleReasons; }
    public void setPossibleReasons(String possibleReasons) { this.possibleReasons = possibleReasons; }

    public String getMatchedKbSummary() { return matchedKbSummary; }
    public void setMatchedKbSummary(String matchedKbSummary) { this.matchedKbSummary = matchedKbSummary; }

    public boolean isMatchedFromKb() { return matchedFromKb; }
    public void setMatchedFromKb(boolean matchedFromKb) { this.matchedFromKb = matchedFromKb; }

    public String getCorneliusResponse() { return corneliusResponse; }
    public void setCorneliusResponse(String corneliusResponse) { this.corneliusResponse = corneliusResponse; }

    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }

    public String getEngineLabel() { return engineLabel; }
    public void setEngineLabel(String engineLabel) { this.engineLabel = engineLabel; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
