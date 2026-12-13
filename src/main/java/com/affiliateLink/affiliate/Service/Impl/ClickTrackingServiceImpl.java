package com.affiliateLink.affiliate.Service.Impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.affiliateLink.affiliate.Entity.AffiliateClick;
import com.affiliateLink.affiliate.Repository.AffiliateClickRepository;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.ClickTrackingService;
import com.affiliateLink.affiliate.Service.IpAddressHasher;
import com.affiliateLink.affiliate.dto.ClickRedirectData;
import com.affiliateLink.offer.CampaignParticipationApi;
import com.affiliateLink.offer.CampaignParticipationData;

@Service
public class ClickTrackingServiceImpl implements ClickTrackingService {

    private final ParticipationRepository participationRepository;
    private final AffiliateClickRepository clickRepository;
    private final CampaignParticipationApi campaignApi;
    private final IpAddressHasher ipAddressHasher;

    public ClickTrackingServiceImpl(
            ParticipationRepository participationRepository,
            AffiliateClickRepository clickRepository,
            CampaignParticipationApi campaignApi,
            IpAddressHasher ipAddressHasher) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.campaignApi = campaignApi;
        this.ipAddressHasher = ipAddressHasher;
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

        LocalDateTime now = LocalDateTime.now();
        String ipHash = ipAddressHasher.hash(clientIp);

        boolean billable = !clickRepository
                .existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(
                        participation.getId(),
                        ipHash,
                        now.minusMinutes(10));

        UUID clickId = UUID.randomUUID();
        clickRepository.save(new AffiliateClick(
                clickId,
                participation.getId(),
                ipHash,
                billable,
                now));

        return new ClickRedirectData(campaign.landingUrl(), clickId);
    }
}