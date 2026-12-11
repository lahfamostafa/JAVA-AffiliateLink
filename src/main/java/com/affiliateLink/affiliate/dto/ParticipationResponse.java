package com.affiliateLink.affiliate.dto;

import java.time.LocalDateTime;

public record ParticipationResponse(
        Long id,
        Long publisherId,
        Long campaignId,
        String affiliateCode,
        String affiliateLink,
        boolean active,
        LocalDateTime createdAt
) {}
