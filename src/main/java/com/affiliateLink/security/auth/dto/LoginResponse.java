package com.affiliateLink.security.auth.dto;

import com.affiliateLink.profile.Entity.ProfileRole;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    String refreshToken,
    long refreshExpiresIn,
    Long id,
    String email,
    ProfileRole role
) {
}