package com.affiliateLink.offer.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.affiliateLink.offer.Entity.Campaign;
import com.affiliateLink.offer.Entity.CampaignStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;


public interface CampaignRepository extends JpaRepository<Campaign,Long>{
    List<Campaign> getCampaignsByStatus(CampaignStatus status);
    boolean existsByOffer_IdAndNameIgnoreCase(Long offerId, String name);
    Optional<Campaign> findByOffer_IdAndStatus(Long offerId, CampaignStatus status);
    List<Campaign> findByOffer_AdvertiserIdAndStatus(Long advertiserId, CampaignStatus status); 
    List<Campaign> findByStartDateBetweenAndStatus(LocalDate date1,LocalDate date2, CampaignStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Campaign c where c.id = :id")
    Optional<Campaign> findByIdForUpdate(@Param("id") Long id);
    Page<Campaign> findByOffer_AdvertiserIdOrderByIdDesc(Long advertiserId, Pageable pageable);
}
