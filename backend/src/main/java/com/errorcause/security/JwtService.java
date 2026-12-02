package com.errorcause.security;

import com.errorcause.model.JwtTokenRecord;
import com.errorcause.model.User;
import com.errorcause.repository.JwtTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;
    private final JwtTokenRepository jwtTokenRepository;

    public JwtService(
            @Value("${errorcause.jwt.secret}") String secret,
            @Value("${errorcause.jwt.expiration-ms:86400000}") long expirationMs,
            JwtTokenRepository jwtTokenRepository) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
        this.jwtTokenRepository = jwtTokenRepository;
    }

    public record IssuedToken(String token, String jti, Instant expiresAt) {}

    @Transactional
    public IssuedToken issueToken(User user, String clientType) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expirationMs);

        JwtTokenRecord record = new JwtTokenRecord();
        record.setJti(jti);
        record.setUser(user);
        record.setIssuedAt(now);
        record.setExpiresAt(expiresAt);
        record.setRevoked(false);
        record.setClientType(clientType != null && !clientType.isBlank() ? clientType.toUpperCase() : "WEB");
        jwtTokenRepository.save(record);

        String jwt = Jwts.builder()
                .id(jti)
                .subject(user.getEmail())
                .claim("uid", user.getId().toString())
                .claim("name", user.getName())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();

        return new IssuedToken(jwt, jti, expiresAt);
    }

    public Optional<Claims> parseAndValidateWithJti(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String jti = claims.getId();
            if (jti == null || jti.isBlank()) {
                return Optional.empty();
            }

            Optional<JwtTokenRecord> tokenRecord = jwtTokenRepository.findByJti(jti);
            if (tokenRecord.isEmpty()) {
                return Optional.empty();
            }

            JwtTokenRecord rec = tokenRecord.get();
            if (rec.isRevoked() || rec.getExpiresAt().isBefore(Instant.now())) {
                return Optional.empty();
            }

            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    @Transactional
    public void revokeByJti(String jti) {
        if (jti == null || jti.isBlank()) return;
        jwtTokenRepository.findByJti(jti).ifPresent(rec -> {
            rec.setRevoked(true);
            rec.setRevokedAt(Instant.now());
            jwtTokenRepository.save(rec);
        });
    }

    @Transactional
    public int revokeAllForUser(UUID userId) {
        return jwtTokenRepository.revokeAllActiveByUserId(userId, Instant.now());
    }
}
