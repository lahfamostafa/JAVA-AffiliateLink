package com.affiliateLink.affiliate.Service.Impl;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.affiliateLink.affiliate.Entity.AffiliateClick;
import com.affiliateLink.affiliate.Entity.Conversion;
import com.affiliateLink.affiliate.Entity.Participation;
import com.affiliateLink.affiliate.Repository.AffiliateClickRepository;
import com.affiliateLink.affiliate.Repository.ConversionRepository;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.ConversionService;
import com.affiliateLink.affiliate.dto.ConversionSubmissionResult;
import com.affiliateLink.affiliate.dto.PostbackRequest;
import com.affiliateLink.offer.CampaignPostbackApi;
import com.affiliateLink.offer.CampaignPostbackData;

@Service
public class ConversionServiceImpl implements ConversionService {

    private final ConversionRepository conversionRepository;
    private final AffiliateClickRepository clickRepository;
    private final ParticipationRepository participationRepository;
    private final CampaignPostbackApi campaignApi;

    public ConversionServiceImpl(
            ConversionRepository conversionRepository,
            AffiliateClickRepository clickRepository,
            ParticipationRepository participationRepository,
            CampaignPostbackApi campaignApi) {
        this.conversionRepository = conversionRepository;
        this.clickRepository = clickRepository;
        this.participationRepository = participationRepository;
        this.campaignApi = campaignApi;
    }

    @Override
    @Transactional
    public ConversionSubmissionResult submit(Long advertiserId, PostbackRequest request) {
        if (conversionRepository.existsByAdvertiserIdAndOrderId(
                advertiserId, request.orderId())) {
            return new ConversionSubmissionResult(true);
        }

        AffiliateClick click = clickRepository.findByClickId(request.clickId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Clic introuvable."));

        Participation participation = participationRepository.findById(click.getParticipationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation introuvable."));

        CampaignPostbackData campaign = campaignApi.findPostbackData(participation.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campagne introuvable."));

        if (!campaign.advertiserId().equals(advertiserId)) {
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
            case LEAD -> campaign.acceptsLead();
            case SALE -> campaign.acceptsSale();
        };

        if (!supported) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le type de conversion ne correspond pas au modèle de la campagne.");
        }

        conversionRepository.save(new Conversion(
                request.clickId(),
                advertiserId,
                request.orderId(),
                request.type(),
                LocalDateTime.now()));

        return new ConversionSubmissionResult(false);
    }
}