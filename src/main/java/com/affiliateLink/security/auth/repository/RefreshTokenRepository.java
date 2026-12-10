package com.affiliateLink.security.auth.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.affiliateLink.security.auth.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE RefreshToken token
        SET token.revokedAt = :now
        WHERE token.id = :id
                AND token.revokedAt IS NULL
                AND token.expiresAt > :now
        """)
    int revokeIfActive(@Param("id") Long id,@Param("now") LocalDateTime now);

    @Modifying
    @Query("""
        UPDATE RefreshToken token
        SET token.revokedAt = :now
        WHERE token.tokenHash = :tokenHash
                AND token.revokedAt IS NULL
        """)
    int revokeByTokenHash(@Param("tokenHash") String tokenHash,@Param("now") LocalDateTime now);
}