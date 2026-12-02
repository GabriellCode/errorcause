package com.errorcause.repository;

import com.errorcause.model.JwtTokenRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JwtTokenRepository extends JpaRepository<JwtTokenRecord, String> {
    Optional<JwtTokenRecord> findByJti(String jti);
    List<JwtTokenRecord> findByUserIdAndRevokedFalse(UUID userId);

    @Modifying
    @Query("UPDATE JwtTokenRecord t SET t.revoked = true, t.revokedAt = :now WHERE t.user.id = :userId AND t.revoked = false")
    int revokeAllActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
}
