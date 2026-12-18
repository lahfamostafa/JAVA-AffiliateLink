package com.affiliateLink.affiliate.Service.Impl;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.annotation.Observed;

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

    private static final Logger log = LoggerFactory.getLogger(ClickTrackingServiceImpl.class);

    private final ParticipationRepository participationRepository;
    private final AffiliateClickRepository clickRepository;
    private final CampaignApi campaignApi;
    private final IpAddressHasher ipAddressHasher;
    private final CommissionRepository commissionRepository;
    private final MeterRegistry meterRegistry;

    public ClickTrackingServiceImpl(
            ParticipationRepository participationRepository,
            AffiliateClickRepository clickRepository,
            CampaignApi campaignApi,
            IpAddressHasher ipAddressHasher,
            CommissionRepository commissionRepository,
            MeterRegistry meterRegistry) {
        this.participationRepository = participationRepository;
        this.clickRepository = clickRepository;
        this.campaignApi = campaignApi;
        this.ipAddressHasher = ipAddressHasher;
        this.commissionRepository = commissionRepository;
        this.meterRegistry = meterRegistry;
    }

    // @Observed crée automatiquement un span OpenTelemetry et un timer Micrometer pour mesurer la latence du clic.
    @Override
    @Transactional
    @Observed(name = "affiliate.click.record", contextualName = "record-affiliate-click")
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

        // Métrique métier personnalisée : compte chaque clic d'affiliation validé et enregistré
        // avec le tag "billable" pour distinguer les clics facturables des doublons dans Grafana.
        Counter.builder("affiliate.clicks")
                .description("Nombre total de clics d'affiliation enregistrés")
                .tag("billable", String.valueOf(billable))
                .register(meterRegistry)
                .increment();

        // Log structuré sûr : traceId/spanId sont ajoutés via MDC ; aucune IP brute ni donnée sensible n'est loggée.
        log.info("Clic d'affiliation enregistré: participationId={}, campaignId={}, billable={}",
                participation.getId(), payout.campaignId(), billable);

        return new ClickRedirectData(campaign.landingUrl(), clickId);
    }
}