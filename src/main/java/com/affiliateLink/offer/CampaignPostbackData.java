package com.affiliateLink.offer;

public record CampaignPostbackData(
    Long campaignId,
    Long advertiserId,
    boolean acceptsLead,
    boolean acceptsSale
) {}