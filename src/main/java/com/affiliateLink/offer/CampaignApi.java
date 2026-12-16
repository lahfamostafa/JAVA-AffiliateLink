package com.affiliateLink.offer;

import java.math.BigDecimal;
import java.util.Optional;

public interface CampaignApi {
    Optional<CampaignParticipationData> findById(Long campaignId);

    Optional<CampaignPostbackData> findPostbackData(Long campaignId);

    Optional<CampaignPayoutData> findPayoutData(Long campaignId);

    boolean reserveBudget(Long campaignId, BigDecimal amount);

    void releaseBudget(Long campaignId, BigDecimal amount);
}