package com.affiliateLink.affiliate.dto;

import java.math.BigDecimal;

public record DashboardMetrics(
    long billableClicks,
    long nonBillableClicks,
    long conversions,
    long pendingCommissions,
    long validatedCommissions,
    long refusedCommissions,
    BigDecimal earnedAmount) {
        
    public static DashboardMetrics zero(){
        return new DashboardMetrics(0,0,0,0,0,0,BigDecimal.ZERO);
    }
}
