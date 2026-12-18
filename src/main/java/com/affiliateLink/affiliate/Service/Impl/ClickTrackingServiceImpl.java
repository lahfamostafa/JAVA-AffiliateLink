package com.affiliateLink.affiliate.Service.Impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.affiliateLink.affiliate.Entity.AffiliateClick;
import com.affiliateLink.affiliate.Entity.Commission;
import com.affiliateLink.affiliate.Repository.AffiliateClickRepository;
import com.affiliateLink.affiliate.Repository.CommissionRepository;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.ClickTrackingService;
import com.affiliateLink.affiliate.Service.IpAddressHasher;
import com.affiliateLink.affiliate.dto.ClickRedirectData;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignParticipationData;
import com.affiliateLink.offer.CampaignPayoutData;
import com.affiliateLink.offer.PayoutModel;

@Service
public class ClickTrackingServiceImpl implements ClickTrackingService {

    private final ParticipationRepository participationRepository;
    private final AffiliateClickRepository clickRepository;
    private final CampaignApi campaignApi;
    private final IpAddressHasher ipAddressHasher;
    private final CommissionRepository commissionRepository;

    public ClickTrackingServiceImpl(
            ParticipationRepository participationRepository,
            AffiliateClickRepository clickRepository,
            CampaignApi campaignApi,
            IpAddressHasher ipAddressHasher,
            CommissionRepository commissionRepository) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.campaignApi = campaignApi;
        this.ipAddressHasher = ipAddressHasher;
        this.commissionRepository = commissionRepository;
    }

    @Override
    @Transactional
    public ClickRedirectData recordClick(String affiliateCode, String clientIp) {
        var participation = participationRepository
                .findActiveByAffiliateCodeForUpdate(affiliateCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lien d'affiliation introuvable."));

        CampaignParticipationData campaign = campaignApi
                .findById(participation.getCampaignId())
                .filter(CampaignParticipationData::active)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lien d'affiliation introuvable."));

        CampaignPayoutData payout = campaignApi
                .findPayoutData(participation.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campagne introuvable."));

        LocalDateTime now = LocalDateTime.now();
        String ipHash = ipAddressHasher.hash(clientIp);

        boolean billable = !clickRepository
                .existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
                        participation.getId(),
                        ipHash,
                        now.minusMinutes(10));
        
        boolean cpcCommissionReserved = false;

        if (billable && payout.payoutModel() == PayoutModel.CPC) {
                cpcCommissionReserved = campaignApi.reserveBudget(
                        payout.campaignId(),
                        payout.payoutValue());

                if (!cpcCommissionReserved) {
                        billable = false;
                }
        }

        UUID clickId = UUID.randomUUID();
        clickRepository.save(new AffiliateClick(
                clickId,
                participation.getId(),
                ipHash,
                billable,
                now));

        if (cpcCommissionReserved) {
                commissionRepository.save(new Commission(
                        payout.campaignId(),
                        participation.getId(),
                        null,
                        clickId,
                        payout.payoutValue()));
        }

        return new ClickRedirectData(campaign.landingUrl(), clickId);
    }
}