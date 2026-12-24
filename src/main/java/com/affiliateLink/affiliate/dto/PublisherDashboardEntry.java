package com.affiliateLink.affiliate.dto;

public record PublisherDashboardEntry(
    Long participationId,
    Long campaignId,
    String affiliateCode,
    boolean active,
    DashboardMetrics metrics
) {}