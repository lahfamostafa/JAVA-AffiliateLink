package com.affiliateLink.affiliate.Service.Impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.micrometer.observation.annotation.Observed;

import com.affiliateLink.affiliate.Entity.AffiliateClick;
import com.affiliateLink.affiliate.Entity.Commission;
import com.affiliateLink.affiliate.Entity.Conversion;
import com.affiliateLink.affiliate.Entity.Participation;
import com.affiliateLink.affiliate.Repository.AffiliateClickRepository;
import com.affiliateLink.affiliate.Repository.CommissionRepository;
import com.affiliateLink.affiliate.Repository.ConversionRepository;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.ConversionService;
import com.affiliateLink.affiliate.dto.ConversionSubmissionResult;
import com.affiliateLink.affiliate.dto.PostbackRequest;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignPayoutData;
import com.affiliateLink.offer.PayoutModel;

@Service
public class ConversionServiceImpl implements ConversionService {

    private final ConversionRepository conversionRepository;
    private final AffiliateClickRepository clickRepository;
    private final ParticipationRepository participationRepository;
    private final CampaignApi campaignApi;
    private final CommissionRepository commissionRepository;
    private static final Logger log =
        LoggerFactory.getLogger(ConversionServiceImpl.class);

    public ConversionServiceImpl(
            ConversionRepository conversionRepository,
            AffiliateClickRepository clickRepository,
            ParticipationRepository participationRepository,
            CampaignApi campaignApi,
            CommissionRepository commissionRepository) {
        this.conversionRepository = conversionRepository;
        this.clickRepository = clickRepository;
        this.participationRepository = participationRepository;
        this.campaignApi = campaignApi;
        this.commissionRepository = commissionRepository;
    }

    // @Observed crée un span OpenTelemetry dédié pour tracer le traitement d'un postback de conversion.
    @Override
    @Transactional
    @Observed(name = "affiliate.conversion.submit", contextualName = "submit-conversion")
    public ConversionSubmissionResult submit(Long advertiserId, PostbackRequest request) {
        if (conversionRepository.existsByAdvertiserIdAndOrderId(
                advertiserId, request.orderId())) {
            return new ConversionSubmissionResult(true);
        }

        AffiliateClick click = clickRepository.findByClickId(request.clickId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Clic introuvable."));

        Participation participation = participationRepository
                .findById(click.getParticipationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation introuvable."));

        CampaignPayoutData campaign = campaignApi
                .findPayoutData(participation.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campagne introuvable."));

        if (!campaign.advertiserId().equals(advertiserId)) {
            log.warn(
            "Postback refusé: clickId={}, authenticatedAdvertiserId={}, campaignAdvertiserId={}",
            request.clickId(),
            advertiserId,
            campaign.advertiserId());
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cet advertiser ne peut pas déclarer ce clic.");
        }

        if (click.getClickedAt().isBefore(LocalDateTime.now().minusDays(30))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La fenêtre d'attribution est dépassée.");
        }

        boolean supported = switch (request.type()) {
            case LEAD -> campaign.payoutModel() == PayoutModel.CPL;
            case SALE -> campaign.payoutModel() == PayoutModel.CPA_FIXED
                    || campaign.payoutModel() == PayoutModel.CPA_PERCENT;
        };

        if (!supported) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le type de conversion ne correspond pas au modèle de la campagne.");
        }

        if (campaign.payoutModel() == PayoutModel.CPA_PERCENT
                && request.saleAmount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le montant de vente est obligatoire pour CPA_PERCENT.");
        }

        BigDecimal commissionAmount = switch (campaign.payoutModel()) {
            case CPL, CPA_FIXED -> campaign.payoutValue();
            case CPA_PERCENT -> request.saleAmount()
                    .multiply(campaign.payoutValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            case CPC -> throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Une campagne CPC ne reçoit pas de postback.");
        };

        if (commissionAmount.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le montant calculé de la commission doit être positif.");
        }

        if (!campaignApi.reserveBudget(campaign.campaignId(), commissionAmount)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Campagne inactive ou budget insuffisant.");
        }

        Conversion conversion = conversionRepository.save(new Conversion(
                request.clickId(),
                advertiserId,
                request.orderId(),
                request.type(),
                request.saleAmount(),
                LocalDateTime.now()));

        commissionRepository.save(new Commission(
                campaign.campaignId(),
                participation.getId(),
                conversion.getId(),
                null,
                commissionAmount));

        return new ConversionSubmissionResult(false);
    }
}