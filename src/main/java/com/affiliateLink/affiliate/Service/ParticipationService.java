package com.affiliateLink.affiliate.Service;

import com.affiliateLink.affiliate.dto.ParticipationResponse;

public interface ParticipationService {
    ParticipationResponse joinCampaign(Long campaignId, Long publisherId);
}
