package com.affiliateLink.affiliate.Service;

import com.affiliateLink.affiliate.dto.CommissionDecisionRequest;

public interface CommissionService {
    void decide(Long advertiserId, Long commissionId, CommissionDecisionRequest request);
}