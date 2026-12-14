package com.affiliateLink.affiliate.dto;

import java.util.UUID;

import com.affiliateLink.affiliate.Entity.ConversionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostbackRequest(
        @NotNull UUID clickId,
        @NotBlank String orderId,
        @NotNull ConversionType type) {}