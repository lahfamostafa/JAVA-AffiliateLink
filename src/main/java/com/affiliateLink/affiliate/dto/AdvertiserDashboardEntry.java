package com.affiliateLink.affiliate.dto;

public record AdvertiserDashboardEntry(
    Long campaignId,
    String campaignName,
    DashboardMetrics metrics
) {}