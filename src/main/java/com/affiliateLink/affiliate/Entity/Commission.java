package com.affiliateLink.affiliate.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.affiliateLink.exception.InvalidStatusTransitionException;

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
    name = "commissions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_commission_conversion",
            columnNames = "conversion_id"),
        @UniqueConstraint(
            name = "uk_commission_click",
            columnNames = "click_id")
    }
)
@Getter
public class Commission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "participation_id", nullable = false)
    private Long participationId;

    @Column(name = "conversion_id")
    private Long conversionId;

    @Column(name = "click_id")
    private UUID clickId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CommissionStatus status;

    @Column(name = "refusal_reason", length = 500)
    private String refusalReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Commission() {}

    public Commission(
            Long campaignId,
            Long participationId,
            Long conversionId,
            UUID clickId,
            BigDecimal amount) {
        this.campaignId = campaignId;
        this.participationId = participationId;
        this.conversionId = conversionId;
        this.clickId = clickId;
        this.amount = amount;
        this.status = CommissionStatus.EN_ATTENTE;
        this.createdAt = LocalDateTime.now();
    }

    public void validate() {
        ensurePending();
        this.status = CommissionStatus.VALIDEE;
        this.refusalReason = null;
    }

    public void refuse(String reason) {
        ensurePending();

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Un motif est obligatoire pour refuser une commission.");
        }

        this.status = CommissionStatus.REFUSEE;
        this.refusalReason = reason.trim();
    }

    private void ensurePending() {
        if (this.status != CommissionStatus.EN_ATTENTE) {
            throw new InvalidStatusTransitionException(
                    "Seule une commission EN_ATTENTE peut être modifiée.");
        }
    }
}