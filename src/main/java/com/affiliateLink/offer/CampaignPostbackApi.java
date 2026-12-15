package com.affiliateLink.offer;

import java.util.Optional;

public interface CampaignPostbackApi {
    Optional<CampaignPostbackData> findPostbackData(Long campaignId);
}