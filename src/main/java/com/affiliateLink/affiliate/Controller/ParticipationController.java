package com.affiliateLink.affiliate.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.affiliateLink.affiliate.Service.ParticipationService;
import com.affiliateLink.affiliate.dto.ParticipationResponse;
import com.affiliateLink.security.AuthenticatedProfile;

@RestController
@RequestMapping("/api")
public class ParticipationController {

    private final ParticipationService participationService;

    public ParticipationController(ParticipationService participationService) {
        this.participationService = participationService;
    }

    @PostMapping("/campaigns/{campaignId}/participations")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipationResponse joinCampaign(
            @PathVariable Long campaignId,
            @AuthenticationPrincipal AuthenticatedProfile principal) {
        return participationService.joinCampaign(campaignId, principal.getId());
    }
}
