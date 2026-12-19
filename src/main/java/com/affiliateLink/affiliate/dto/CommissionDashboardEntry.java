package com.affiliateLink.affiliate.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.affiliateLink.affiliate.Entity.CommissionStatus;

public record CommissionDashboardEntry(
        Long commissionId,
        Long campaignId,
        Long participationId,
        Long conversionId,
        UUID clickId,
        BigDecimal amount,
        CommissionStatus status,
        String refusalReason,
        LocalDateTime createdAt) {}