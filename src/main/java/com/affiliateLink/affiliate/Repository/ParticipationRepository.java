package com.affiliateLink.affiliate.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.affiliateLink.affiliate.Entity.Participation;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    boolean existsByPublisherIdAndCampaignId(Long publisherId, Long campaignId);
}
