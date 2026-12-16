package com.affiliateLink.affiliate.Service;

import com.affiliateLink.affiliate.dto.ClickRedirectData;

public interface ClickTrackingService {
    ClickRedirectData recordClick(String affiliateCode, String clientIp);
}