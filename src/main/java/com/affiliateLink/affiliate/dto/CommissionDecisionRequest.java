package com.affiliateLink.affiliate.dto;

import com.affiliateLink.affiliate.Entity.CommissionStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommissionDecisionRequest(
        @NotNull CommissionStatus status,
        @Size(max = 500) String refusalReason
) {}