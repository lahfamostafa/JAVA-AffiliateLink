package com.affiliateLink.affiliate.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.affiliateLink.affiliate.Entity.Participation;

import jakarta.persistence.LockModeType;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    boolean existsByPublisherIdAndCampaignId(Long publisherId, Long campaignId);
    Optional<Participation> findByAffiliateCodeAndActiveTrue(String affiliateCode);
    Page<Participation> findByPublisherIdOrderByCreatedAtDesc(Long publisherId, Pageable pageable);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
            select p
            from Participation p
            where p.affiliateCode = :code
            and p.active = true
            """)
    Optional<Participation> findActiveByAffiliateCodeForUpdate(@Param("code") String code);
}
