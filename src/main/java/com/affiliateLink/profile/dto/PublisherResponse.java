package com.affiliateLink.profile.dto;

import java.time.LocalDateTime;

public record PublisherResponse(
        Long id,
        String email,
        String role,
        String status,
        String firstName,
        String lastName,
        String niche,
        String bio,
        String country,
        LocalDateTime createdAt
) {
}