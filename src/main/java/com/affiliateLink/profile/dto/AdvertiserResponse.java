package com.affiliateLink.profile.dto;

import java.time.LocalDateTime;

public record AdvertiserResponse(
        Long id,
        String email,
        String role,
        String status,
        String companyName,
        String sector,
        String website,
        LocalDateTime createdAt
) {
}