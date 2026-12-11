
package com.affiliateLink.affiliate.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(
    name = "participations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_participation_publisher_campaign",
            columnNames = {"publisher_id", "campaign_id"}
        ),
        @UniqueConstraint(
            name = "uk_participation_affiliate_code",
            columnNames = "affiliate_code"
        )
    }
)
@Getter
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "publisher_id", nullable = false)
    private Long publisherId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "affiliate_code", nullable = false, length = 64)
    private String affiliateCode;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean active;

    protected Participation() {
    }

    public Participation(
            Long publisherId,
            Long campaignId,
            String affiliateCode) {

        this.publisherId = publisherId;
        this.campaignId = campaignId;
        this.affiliateCode = affiliateCode;
        this.createdAt = LocalDateTime.now();
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }
}
