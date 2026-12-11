package com.affiliateLink.affiliate.Repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.affiliateLink.affiliate.Entity.AffiliateClick;

public interface AffiliateClickRepository extends JpaRepository<AffiliateClick, Long> {
    boolean existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(Long participationId, String ipHash, LocalDateTime after);
}