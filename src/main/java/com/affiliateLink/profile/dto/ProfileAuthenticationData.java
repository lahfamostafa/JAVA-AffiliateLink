package com.affiliateLink.profile.dto;

public record ProfileAuthenticationData(
        Long id,
        String email,
        String password,
        String role,
        String status
) {
}