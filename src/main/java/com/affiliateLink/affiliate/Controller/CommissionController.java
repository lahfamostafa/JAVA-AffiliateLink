package com.affiliateLink.affiliate.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.affiliateLink.affiliate.Service.CommissionService;
import com.affiliateLink.affiliate.dto.CommissionDecisionRequest;
import com.affiliateLink.security.AuthenticatedProfile;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

    private final CommissionService commissionService;

    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    @PatchMapping("/{commissionId}/status")
    public ResponseEntity<Void> decide(
            @PathVariable Long commissionId,
            @Valid @RequestBody CommissionDecisionRequest request,
            @AuthenticationPrincipal AuthenticatedProfile principal) {

        commissionService.decide(principal.getId(), commissionId, request);
        return ResponseEntity.noContent().build();
    }
}