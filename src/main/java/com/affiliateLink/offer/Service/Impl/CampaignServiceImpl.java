
package com.affiliateLink.offer.Service.Impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.affiliateLink.exception.*;
import com.affiliateLink.offer.Entity.*;
import com.affiliateLink.offer.Repository.CampaignRepository;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignDashboardData;
import com.affiliateLink.offer.CampaignParticipationData;
import com.affiliateLink.offer.CampaignPayoutData;
import com.affiliateLink.offer.CampaignPostbackData;
import com.affiliateLink.offer.PayoutModel;
import com.affiliateLink.offer.Service.CampaignService;
import com.affiliateLink.offer.Service.OfferService;
import com.affiliateLink.offer.dto.*;

@Service 
public class CampaignServiceImpl implements CampaignService, CampaignApi {
    private final CampaignRepository campaignRepository;
    private final OfferService offerService;

    public CampaignServiceImpl(CampaignRepository campaignRepository, OfferService offerService) {
        this.campaignRepository = campaignRepository;
        this.offerService = offerService;
    }

    @Override 
    @Transactional
    public CampaignResponse create(Long offerId, CampaignRequest request) {

        Offer offer = offerService.findById(offerId);

        if (campaignRepository.existsByOffer_IdAndNameIgnoreCase(
            offerId, request.name())) {

            throw new CampaignAlreadyExistsException(
                "Une campagne avec ce nom existe déjà pour cette offre"
            );
        }

        Campaign campaign = new Campaign(
            request.name(),
            request.startDate(),
            request.endDate(),
            request.budget(),
            request.payoutModel(),
            request.payoutValue(),
            offer
        );

        Campaign savedCampaign = campaignRepository.save(campaign);

        return toResponse(savedCampaign);
    }

    @Override
    @Transactional
    public List<CampaignResponse> getCampaignsByStatus(CampaignStatus status) {

        List<Campaign> campaigns = campaignRepository.getCampaignsByStatus(status);

        List<CampaignResponse> responses = new ArrayList<>();

        for (Campaign campaign : campaigns) {
            responses.add(toResponse(campaign));
        }

        return responses;
    }

    @Override
    @Transactional
    public void updateStatus(Long id, CampaignStatusRequest status) {

        Campaign campaign = campaignRepository.findById(id)
            .orElseThrow(() ->
                new CampaignNotExistsException(
                    "Cette campagne n'existe pas"
                )
            );

        switch (status.status()) {

            case ACTIVE:
                Optional<Campaign> activeCampaign =
                    campaignRepository.findByOffer_IdAndStatus(
                        campaign.getOffer().getId(),
                        CampaignStatus.ACTIVE
                    );

                if (activeCampaign.isPresent() && !activeCampaign.get().getId().equals(campaign.getId())) {
                    activeCampaign.get().pause();
                }

                campaign.activate();
                break;

            case PAUSED:

                campaign.pause();
                break;

            case ENDED:

                campaign.end();
                break;

            case DRAFT:

                throw new CampaignStatusException(
                    "Impossible de revenir au statut DRAFT"
                );
        }
    }

    @Override
    @Transactional
    public void pauseActiveCampaignsByAdvertiser(Long advertiserId){
        List<Campaign> campaigns = campaignRepository.findByOffer_AdvertiserIdAndStatus(advertiserId, CampaignStatus.ACTIVE);

        for (Campaign campaign : campaigns) {
            campaign.pause();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CampaignParticipationData> findById(Long campaignId) {
        return campaignRepository.findById(campaignId)
            .map(campaign -> new CampaignParticipationData(
                campaign.getId(),
                campaign.getStatus() == CampaignStatus.ACTIVE,
                campaign.getOffer().getLandingUrl()
            ));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CampaignPostbackData> findPostbackData(Long campaignId) {
        return campaignRepository.findById(campaignId)
            .map(campaign -> {
                PayoutModel model = campaign.getPayoutModel();

                return new CampaignPostbackData(
                    campaign.getId(),
                    campaign.getOffer().getAdvertiserId(),
                    model == PayoutModel.CPL,
                    model == PayoutModel.CPA_FIXED || model == PayoutModel.CPA_PERCENT);
            });
    }

    private CampaignResponse toResponse(Campaign campaign) {

        return new CampaignResponse(
            campaign.getId(),
            campaign.getOffer().getId(),
            campaign.getName(),
            campaign.getStartDate(),
            campaign.getEndDate(),
            campaign.getBudget(),
            campaign.getPayoutModel(),
            campaign.getPayoutValue(),
            campaign.getStatus()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CampaignPayoutData> findPayoutData(Long campaignId) {
        return campaignRepository.findById(campaignId)
            .map(campaign -> new CampaignPayoutData(
                    campaign.getId(),
                    campaign.getOffer().getAdvertiserId(),
                    campaign.getPayoutModel(),
                    campaign.getPayoutValue(),
                    campaign.getBudget()
                ));
    }

    @Override
    @Transactional
    public boolean reserveBudget(Long campaignId, BigDecimal amount) {
        var campaign = campaignRepository.findByIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignNotExistsException(
                        "Cette campagne n'existe pas."));

        return campaign.reserveBudget(amount);
    }

    @Override
    @Transactional
    public void releaseBudget(Long campaignId, BigDecimal amount) {
        Campaign campaign = campaignRepository.findByIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignNotExistsException(
                        "Cette campagne n'existe pas."));

        campaign.releaseReservedBudget(amount);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CampaignDashboardData> findCampaignsByAdvertiserId(
            Long advertiserId,
            Pageable pageable) {

        return campaignRepository
                .findByOffer_AdvertiserIdOrderByIdDesc(
                        advertiserId,
                        pageable
                )
                .map(campaign -> new CampaignDashboardData(
                        campaign.getId(),
                        campaign.getName(),
                        campaign.getBudget(),
                        campaign.getReservedBudget()
                ));
    }

}
