package com.affiliateLink.affiliate.Service.Impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.affiliateLink.affiliate.Entity.Commission;
import com.affiliateLink.affiliate.Entity.Participation;
import com.affiliateLink.affiliate.Repository.CommissionRepository;
import com.affiliateLink.affiliate.Repository.DashboardRepository;
import com.affiliateLink.affiliate.Repository.DashboardStatsProjection;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.DashboardService;
import com.affiliateLink.affiliate.dto.AdvertiserDashboardEntry;
import com.affiliateLink.affiliate.dto.CommissionDashboardEntry;
import com.affiliateLink.affiliate.dto.DashboardMetrics;
import com.affiliateLink.affiliate.dto.PublisherDashboardEntry;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignDashboardData;
import com.affiliateLink.offer.CampaignPayoutData;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ParticipationRepository participationRepository;
    private final CommissionRepository commissionRepository;
    private final DashboardRepository dashboardRepository;
    private final CampaignApi campaignApi;

    public DashboardServiceImpl(
            ParticipationRepository participationRepository,
            CommissionRepository commissionRepository,
            DashboardRepository dashboardRepository,
            CampaignApi campaignApi) {
        this.participationRepository = participationRepository;
        this.commissionRepository = commissionRepository;
        this.dashboardRepository = dashboardRepository;
        this.campaignApi = campaignApi;
    }

    @Override
    public Page<PublisherDashboardEntry> getPublisherDashboard(
            Long publisherId, int page, int size) {
        Page<Participation> participations =
                participationRepository.findByPublisherIdOrderByCreatedAtDesc(
                        publisherId, pageable(page, size));

        List<Long> ids = participations.getContent().stream()
                .map(Participation::getId)
                .toList();

        Map<Long, DashboardMetrics> metrics = ids.isEmpty()
                ? Map.of()
                : toMetrics(dashboardRepository.findParticipationStats(ids));

        return participations.map(p -> new PublisherDashboardEntry(
                p.getId(),
                p.getCampaignId(),
                p.getAffiliateCode(),
                p.isActive(),
                metrics.getOrDefault(p.getId(), DashboardMetrics.zero())));
    }

    @Override
    public Page<CommissionDashboardEntry> getPublisherCommissions(
            Long publisherId, Long participationId, int page, int size) {
        Participation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation introuvable."));

        if (!participation.getPublisherId().equals(publisherId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cette participation ne vous appartient pas.");
        }

        return commissionRepository
                .findByParticipationIdOrderByCreatedAtDesc(
                        participationId, pageable(page, size))
                .map(this::toCommissionEntry);
    }

    @Override
    public Page<AdvertiserDashboardEntry> getAdvertiserDashboard(
            Long advertiserId, int page, int size) {
        Page<CampaignDashboardData> campaigns =
                campaignApi.findCampaignsByAdvertiserId(
                        advertiserId, pageable(page, size));

        List<Long> ids = campaigns.getContent().stream()
                .map(CampaignDashboardData::campaignId)
                .toList();

        Map<Long, DashboardMetrics> metrics = ids.isEmpty()
                ? Map.of()
                : toMetrics(dashboardRepository.findCampaignStats(ids));

        return campaigns.map(c -> new AdvertiserDashboardEntry(
                c.campaignId(),
                c.campaignName(),
                c.budget(),
                c.reservedBudget(),
                c.budget().subtract(c.reservedBudget()),
                metrics.getOrDefault(
                        c.campaignId(),
                        DashboardMetrics.zero()
                )
        ));
    }

    @Override
    public Page<CommissionDashboardEntry> getAdvertiserCommissions(
            Long advertiserId, Long campaignId, int page, int size) {
        CampaignPayoutData campaign = campaignApi.findPayoutData(campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campagne introuvable."));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cette campagne ne vous appartient pas.");
        }

        return commissionRepository
                .findByCampaignIdOrderByCreatedAtDesc(
                        campaignId, pageable(page, size))
                .map(this::toCommissionEntry);
    }

    private Pageable pageable(int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "page doit être >= 0 et size doit être entre 1 et "
                            + MAX_PAGE_SIZE + ".");
        }
        return PageRequest.of(page, size);
    }

    private Map<Long, DashboardMetrics> toMetrics(
            List<DashboardStatsProjection> rows) {
        return rows.stream().collect(Collectors.toMap(
                DashboardStatsProjection::getDashboardId,
                row -> new DashboardMetrics(
                        zeroIfNull(row.getBillableClicks()),
                        zeroIfNull(row.getNonBillableClicks()),
                        zeroIfNull(row.getConversions()),
                        zeroIfNull(row.getPendingCommissions()),
                        zeroIfNull(row.getValidatedCommissions()),
                        zeroIfNull(row.getRefusedCommissions()),
                        amountOrZero(row.getPendingAmount()),
                        amountOrZero(row.getEarnedAmount()),
                        amountOrZero(row.getRefusedAmount())
                )));
    }

    private long zeroIfNull(Long value) {
        return value == null ? 0 : value;
    }

    private BigDecimal amountOrZero(BigDecimal amount) {

        if (amount == null) {
        return BigDecimal.ZERO;
        }

        return amount;
    }

    private CommissionDashboardEntry toCommissionEntry(Commission c) {
        return new CommissionDashboardEntry(
                c.getId(),
                c.getCampaignId(),
                c.getParticipationId(),
                c.getConversionId(),
                c.getClickId(),
                c.getAmount(),
                c.getStatus(),
                c.getRefusalReason(),
                c.getCreatedAt());
    }
}