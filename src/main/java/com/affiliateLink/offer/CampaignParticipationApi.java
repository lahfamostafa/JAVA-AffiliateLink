package com.affiliateLink.offer;

import java.util.Optional;

public interface CampaignParticipationApi {
    Optional<CampaignParticipationData> findById(Long campaignId);
}
