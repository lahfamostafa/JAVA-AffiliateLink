package com.affiliateLink.affiliate.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.affiliateLink.affiliate.Entity.Commission;

import jakarta.persistence.LockModeType;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Commission c where c.id = :id")
    Optional<Commission> findByIdForUpdate(@Param("id") Long id);
    Page<Commission> findByParticipationIdOrderByCreatedAtDesc(Long participationId, Pageable pageable);
    Page<Commission> findByCampaignIdOrderByCreatedAtDesc(Long campaignId, Pageable pageable);
}