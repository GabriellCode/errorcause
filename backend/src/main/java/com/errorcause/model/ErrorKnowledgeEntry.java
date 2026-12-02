package com.errorcause.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "error_knowledge_base")
public class ErrorKnowledgeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "error_type", nullable = false, length = 140)
    private String errorType;

    @Column(name = "error_code", length = 80)
    private String errorCode;

    @Column(name = "stack_tag", nullable = false, length = 80)
    private String stackTag;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String keywords;

    @Column(name = "root_cause", nullable = false, columnDefinition = "TEXT")
    private String rootCause;

    @Column(name = "debug_steps", nullable = false, columnDefinition = "TEXT")
    private String debugSteps;

    @Column(name = "verification_checks", nullable = false, columnDefinition = "TEXT")
    private String verificationChecks;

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

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getErrorType() { return errorType; }
    public void setErrorType(String errorType) { this.errorType = errorType; }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public String getStackTag() { return stackTag; }
    public void setStackTag(String stackTag) { this.stackTag = stackTag; }

    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }

    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }

    public String getDebugSteps() { return debugSteps; }
    public void setDebugSteps(String debugSteps) { this.debugSteps = debugSteps; }

    public String getVerificationChecks() { return verificationChecks; }
    public void setVerificationChecks(String verificationChecks) { this.verificationChecks = verificationChecks; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
