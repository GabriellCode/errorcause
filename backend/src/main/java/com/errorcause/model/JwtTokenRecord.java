package com.errorcause.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "jwt_tokens", indexes = {
    @Index(name = "idx_jwt_tokens_user_id", columnList = "user_id"),
    @Index(name = "idx_jwt_tokens_expires_at", columnList = "expires_at")
})
public class JwtTokenRecord {

    @Id
    @Column(length = 64, nullable = false, updatable = false)
    private String jti;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "client_type", length = 30)
    private String clientType = "WEB";

    public String getJti() { return jti; }
    public void setJti(String jti) { this.jti = jti; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public boolean isRevoked() { return revoked; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }

    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }

    public String getClientType() { return clientType; }
    public void setClientType(String clientType) { this.clientType = clientType; }
}
