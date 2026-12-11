package com.affiliateLink.affiliate.Service.Impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.affiliateLink.affiliate.Entity.Participation;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.AffiliateCodeGenerator;
import com.affiliateLink.affiliate.Service.ParticipationService;
import com.affiliateLink.affiliate.dto.ParticipationResponse;
import com.affiliateLink.exception.CampaignNotExistsException;
import com.affiliateLink.exception.ParticipationConflictException;
import com.affiliateLink.offer.CampaignParticipationApi;
import com.affiliateLink.offer.CampaignParticipationData;
import com.affiliateLink.profile.PublisherProfileApi;

@Service
public class ParticipationServiceImpl implements ParticipationService {

    private final ParticipationRepository participationRepository;
    private final AffiliateCodeGenerator affiliateCodeGenerator;
    private final PublisherProfileApi publisherProfileApi;
    private final CampaignParticipationApi campaignParticipationApi;

    public ParticipationServiceImpl(
            ParticipationRepository participationRepository,
            AffiliateCodeGenerator affiliateCodeGenerator,
            PublisherProfileApi publisherProfileApi,
            CampaignParticipationApi campaignParticipationApi) {
        this.participationRepository = participationRepository;
        this.affiliateCodeGenerator = affiliateCodeGenerator;
        this.publisherProfileApi = publisherProfileApi;
        this.campaignParticipationApi = campaignParticipationApi;
    }

    @Override
    @Transactional
    public ParticipationResponse joinCampaign(Long campaignId, Long publisherId) {

        if (!publisherProfileApi.isActivePublisher(publisherId)) {
            throw new ParticipationConflictException("Seul un publisher actif peut participer.");
        }

        CampaignParticipationData campaign = campaignParticipationApi.findById(campaignId)
                .orElseThrow(() -> new CampaignNotExistsException("Cette campagne n'existe pas."));

        if (!campaign.active()) {
            throw new ParticipationConflictException("La campagne n'est pas active.");
        }

        if (participationRepository.existsByPublisherIdAndCampaignId(publisherId, campaignId)) {
            throw new ParticipationConflictException("Une seule participation par campagne.");
        }

        Participation participation = new Participation(
                publisherId,
                campaignId,
                affiliateCodeGenerator.generate());

        try {
            Participation saved = participationRepository.saveAndFlush(participation);
            return new ParticipationResponse(
                    saved.getId(),
                    saved.getPublisherId(),
                    saved.getCampaignId(),
                    saved.getAffiliateCode(),
                    "/r/" + saved.getAffiliateCode(),
                    saved.isActive(),
                    saved.getCreatedAt());
        } catch (DataIntegrityViolationException ex) {
            throw new ParticipationConflictException(
                    "Une seule participation par campagne.");
        }
    }
}
