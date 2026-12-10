package com.affiliateLink.security.auth.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.affiliateLink.security.auth.entity.RefreshToken;
import com.affiliateLink.security.auth.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,@Value("${security.jwt.refresh-expiration}") long refreshExpiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpiration = refreshExpiration;
    }

    @Transactional
    public IssuedRefreshToken create(Long profileId) {

        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plus(Duration.ofMillis(refreshExpiration));

        RefreshToken refreshToken = new RefreshToken(tokenHash, profileId, expiresAt);

        refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(rawToken, refreshExpiration / 1000, profileId);
    }

    @Transactional
    public IssuedRefreshToken rotate(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken existingToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(this::invalidToken);

        if (existingToken.isRevoked() || existingToken.isExpired()) {
            throw invalidToken();
        }

        LocalDateTime now = LocalDateTime.now();

        int updatedRows = refreshTokenRepository.revokeIfActive(existingToken.getId(), now);

        if (updatedRows != 1) {
            throw invalidToken();
        }

        return create(existingToken.getProfileId());
    }

    @Transactional
    public void revoke(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.revokeByTokenHash(tokenHash, LocalDateTime.now());
    }

    private String generateRawToken() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available.", exception);
        }
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid or expired refresh token.");
    }

    public record IssuedRefreshToken(String token, long expiresIn, Long profileId) {}
}