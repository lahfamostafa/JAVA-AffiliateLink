package com.affiliateLink.affiliate.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.affiliateLink.affiliate.Entity.Commission;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
}