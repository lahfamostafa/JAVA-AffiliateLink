package com.affiliateLink.offer;

import java.math.BigDecimal;

public record CampaignDashboardData(
        Long campaignId,
        String campaignName,
        BigDecimal budget,
        BigDecimal reservedBudget
) {}