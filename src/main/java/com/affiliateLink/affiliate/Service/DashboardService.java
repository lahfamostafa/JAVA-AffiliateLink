package com.affiliateLink.affiliate.Service;

import org.springframework.data.domain.Page;

import com.affiliateLink.affiliate.dto.AdvertiserDashboardEntry;
import com.affiliateLink.affiliate.dto.CommissionDashboardEntry;
import com.affiliateLink.affiliate.dto.PublisherDashboardEntry;

public interface DashboardService {
    Page<PublisherDashboardEntry> getPublisherDashboard(Long publisherId, int page, int size);

    Page<CommissionDashboardEntry> getPublisherCommissions(Long publisherId, Long participationId, int page, int size);

    Page<AdvertiserDashboardEntry> getAdvertiserDashboard(Long advertiserId, int page, int size);

    Page<CommissionDashboardEntry> getAdvertiserCommissions(Long advertiserId, Long campaignId, int page, int size);
}