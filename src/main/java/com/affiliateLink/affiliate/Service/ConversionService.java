package com.affiliateLink.affiliate.Service;

import com.affiliateLink.affiliate.dto.ConversionSubmissionResult;
import com.affiliateLink.affiliate.dto.PostbackRequest;

public interface ConversionService {
    ConversionSubmissionResult submit(Long advertiserId, PostbackRequest request);
}