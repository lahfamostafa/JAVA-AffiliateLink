package com.affiliateLink.affiliate.dto;

import java.math.BigDecimal;

public record AdvertiserDashboardEntry(
        Long campaignId,
        String campaignName,
        BigDecimal budget,
        BigDecimal reservedBudget,
        BigDecimal remainingBudget,
        DashboardMetrics metrics
) {}