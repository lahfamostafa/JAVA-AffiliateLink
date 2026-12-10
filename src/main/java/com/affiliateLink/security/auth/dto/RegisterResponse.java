package com.affiliateLink.security.auth.dto;

public record RegisterResponse(
        Long id,
        String email,
        String role,
        String status
) {}