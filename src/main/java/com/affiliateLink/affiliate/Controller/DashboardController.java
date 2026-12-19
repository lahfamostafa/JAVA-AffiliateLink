package com.affiliateLink.affiliate.Controller;

import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.affiliateLink.affiliate.Service.DashboardService;
import com.affiliateLink.affiliate.dto.AdvertiserDashboardEntry;
import com.affiliateLink.affiliate.dto.CommissionDashboardEntry;
import com.affiliateLink.affiliate.dto.PublisherDashboardEntry;
import com.affiliateLink.security.AuthenticatedProfile;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/publishers/me/dashboard")
    public Page<PublisherDashboardEntry> publisherDashboard(
            @AuthenticationPrincipal AuthenticatedProfile principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return dashboardService.getPublisherDashboard(
                principal.getId(), page, size);
    }

    @GetMapping("/publishers/me/dashboard/participations/{participationId}/commissions")
    public Page<CommissionDashboardEntry> publisherCommissions(
            @PathVariable Long participationId,
            @AuthenticationPrincipal AuthenticatedProfile principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return dashboardService.getPublisherCommissions(
                principal.getId(), participationId, page, size);
    }

    @GetMapping("/advertisers/me/dashboard")
    public Page<AdvertiserDashboardEntry> advertiserDashboard(
            @AuthenticationPrincipal AuthenticatedProfile principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return dashboardService.getAdvertiserDashboard(
                principal.getId(), page, size);
    }

    @GetMapping("/advertisers/me/dashboard/campaigns/{campaignId}/commissions")
    public Page<CommissionDashboardEntry> advertiserCommissions(
            @PathVariable Long campaignId,
            @AuthenticationPrincipal AuthenticatedProfile principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return dashboardService.getAdvertiserCommissions(
                principal.getId(), campaignId, page, size);
    }
}