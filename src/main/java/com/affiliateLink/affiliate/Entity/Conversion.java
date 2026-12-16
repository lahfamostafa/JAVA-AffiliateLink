package com.affiliateLink.affiliate.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Table(
    name = "conversions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_conversion_advertiser_order",
        columnNames = {"advertiser_id", "order_id"}
    )
)
@Getter
public class Conversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "click_id", nullable = false)
    private UUID clickId;

    @Column(name = "advertiser_id", nullable = false)
    private Long advertiserId;

    @Column(name = "order_id", nullable = false, length = 255)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "conversion_type", nullable = false, length = 20)
    private ConversionType type;

    @Column(name = "sale_amount", precision = 12, scale = 2)
    private BigDecimal saleAmount;

    @Column(name = "converted_at", nullable = false)
    private LocalDateTime convertedAt;

    protected Conversion() {}

    public Conversion(
            UUID clickId,
            Long advertiserId,
            String orderId,
            ConversionType type,
            BigDecimal saleAmount,
            LocalDateTime convertedAt) {
        this.clickId = clickId;
        this.advertiserId = advertiserId;
        this.orderId = orderId;
        this.type = type;
        this.saleAmount = saleAmount;
        this.convertedAt = convertedAt;
    }
}