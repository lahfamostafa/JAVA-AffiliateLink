package com.affiliateLink.affiliate.Repository;

import java.math.BigDecimal;

public interface DashboardStatsProjection {

    Long getDashboardId();

    Long getBillableClicks();

    Long getNonBillableClicks();

    Long getConversions();

    Long getPendingCommissions();

    Long getValidatedCommissions();

    Long getRefusedCommissions();

    BigDecimal getPendingAmount();

    BigDecimal getEarnedAmount();

    BigDecimal getRefusedAmount();
}