package com.affiliateLink.affiliate.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.affiliateLink.affiliate.Entity.Conversion;

public interface ConversionRepository extends JpaRepository<Conversion, Long> {
    boolean existsByAdvertiserIdAndOrderId(Long advertiserId, String orderId);
}