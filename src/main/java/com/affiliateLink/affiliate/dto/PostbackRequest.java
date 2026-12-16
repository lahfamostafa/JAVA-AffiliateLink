package com.affiliateLink.affiliate.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.affiliateLink.affiliate.Entity.ConversionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostbackRequest(
        @NotNull UUID clickId,
        @NotBlank String orderId,
        @NotNull ConversionType type,
        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal saleAmount
) {}