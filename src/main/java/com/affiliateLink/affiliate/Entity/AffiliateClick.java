package com.affiliateLink.affiliate.Entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Table(name = "clicks", uniqueConstraints = @UniqueConstraint(name = "uk_click_click_id", columnNames = "click_id"))
@Getter
public class AffiliateClick {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "click_id", nullable = false)
    private UUID clickId;

    @Column(name = "participation_id", nullable = false)
    private Long participationId;

    @Column(name = "ip_hash", nullable = false, length = 64)
    private String ipHash;

    @Column(nullable = false)
    private boolean billable;

    @Column(name = "clicked_at", nullable = false)
    private LocalDateTime clickedAt;

    protected AffiliateClick() {
    }

    public AffiliateClick(
            UUID clickId,
            Long participationId,
            String ipHash,
            boolean billable,
            LocalDateTime clickedAt) {
        this.clickId = clickId;
        this.participationId = participationId;
        this.ipHash = ipHash;
        this.billable = billable;
        this.clickedAt = clickedAt;
    }
}