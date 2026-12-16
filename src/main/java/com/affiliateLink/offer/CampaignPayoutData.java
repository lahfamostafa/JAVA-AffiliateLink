package com.affiliateLink.offer;

import java.math.BigDecimal;

public record CampaignPayoutData(
        Long campaignId,
        Long advertiserId,
        PayoutModel payoutModel,
        BigDecimal payoutValue,
        BigDecimal budget
) {}