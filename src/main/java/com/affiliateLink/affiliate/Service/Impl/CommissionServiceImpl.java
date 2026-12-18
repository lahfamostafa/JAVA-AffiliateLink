package com.affiliateLink.affiliate.Service.Impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.micrometer.observation.annotation.Observed;

import com.affiliateLink.affiliate.Entity.Commission;
import com.affiliateLink.affiliate.Entity.CommissionStatus;
import com.affiliateLink.affiliate.Repository.CommissionRepository;
import com.affiliateLink.affiliate.Service.CommissionService;
import com.affiliateLink.affiliate.dto.CommissionDecisionRequest;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignPayoutData;

@Service
public class CommissionServiceImpl implements CommissionService {

    private final CommissionRepository commissionRepository;
    private final CampaignApi campaignApi;

    public CommissionServiceImpl(
            CommissionRepository commissionRepository,
            CampaignApi campaignApi) {
        this.commissionRepository = commissionRepository;
        this.campaignApi = campaignApi;
    }

    // @Observed trace la validation ou le refus d'une commission par l'advertiser.
    @Override
    @Transactional
    @Observed(name = "affiliate.commission.decide", contextualName = "decide-commission")
    public void decide(
            Long advertiserId,
            Long commissionId,
            CommissionDecisionRequest request) {

        Commission commission = commissionRepository.findByIdForUpdate(commissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commission introuvable."));

        CampaignPayoutData campaign = campaignApi.findPayoutData(commission.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campagne introuvable."));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Seul l'advertiser de la campagne peut décider de la commission.");
        }

        if (request.status() == CommissionStatus.VALIDEE) {
            commission.validate();
            return;
        }

        if (request.status() == CommissionStatus.REFUSEE) {
            if (request.refusalReason() == null || request.refusalReason().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Un motif est obligatoire pour refuser une commission.");
            }

            commission.refuse(request.refusalReason());
            campaignApi.releaseBudget(campaign.campaignId(), commission.getAmount());
            return;
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le statut demandé doit être VALIDEE ou REFUSEE.");
    }
}