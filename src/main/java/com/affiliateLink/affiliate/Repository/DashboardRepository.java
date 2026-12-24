package com.affiliateLink.affiliate.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.affiliateLink.affiliate.Entity.Participation;

public interface DashboardRepository extends Repository<Participation, Long> {

    @Query(value = """
            select p.id as "dashboardId",
                    coalesce(click_stats.billable_clicks, 0) as "billableClicks",
                    coalesce(click_stats.non_billable_clicks, 0) as "nonBillableClicks",
                    coalesce(conversion_stats.conversions, 0) as "conversions",
                    coalesce(commission_stats.pending_commissions, 0) as "pendingCommissions",
                    coalesce(commission_stats.validated_commissions, 0) as "validatedCommissions",
                    coalesce(commission_stats.refused_commissions, 0) as "refusedCommissions",
                    coalesce(commission_stats.pending_amount, 0) as "pendingAmount",
                    coalesce(commission_stats.earned_amount, 0) as "earnedAmount",
                    coalesce(commission_stats.refused_amount, 0) as "refusedAmount"
            from participations p
            left join (
                select participation_id,
                       count(*) filter (where billable = true) as billable_clicks,
                       count(*) filter (where billable = false) as non_billable_clicks
                from clicks
                where participation_id in (:ids)
                group by participation_id
            ) click_stats on click_stats.participation_id = p.id
            left join (
                select clicks.participation_id, count(*) as conversions
                from conversions
                join clicks on clicks.click_id = conversions.click_id
                where clicks.participation_id in (:ids)
                group by clicks.participation_id
            ) conversion_stats on conversion_stats.participation_id = p.id
            left join (
                select participation_id,
                       count(*) filter (where status = 'EN_ATTENTE') as pending_commissions,
                       count(*) filter (where status = 'VALIDEE') as validated_commissions,
                       count(*) filter (where status = 'REFUSEE') as refused_commissions,
                       coalesce(
                            sum(amount) filter (where status = 'EN_ATTENTE'), 0
                        ) as pending_amount,

                        coalesce(
                            sum(amount) filter (where status = 'VALIDEE'), 0
                        ) as earned_amount,

                        coalesce(
                            sum(amount) filter (where status = 'REFUSEE'), 0
                        ) as refused_amount
                from commissions
                where participation_id in (:ids)
                group by participation_id
            ) commission_stats on commission_stats.participation_id = p.id
            where p.id in (:ids)
            """, nativeQuery = true)
    List<DashboardStatsProjection> findParticipationStats(
            @Param("ids") List<Long> participationIds);

    @Query(value = """
            select campaign_stats.campaign_id as "dashboardId",
                    coalesce(click_stats.billable_clicks, 0) as "billableClicks",
                    coalesce(click_stats.non_billable_clicks, 0) as "nonBillableClicks",
                    coalesce(conversion_stats.conversions, 0) as "conversions",
                    coalesce(commission_stats.pending_commissions, 0) as "pendingCommissions",
                    coalesce(commission_stats.validated_commissions, 0) as "validatedCommissions",
                    coalesce(commission_stats.refused_commissions, 0) as "refusedCommissions",
                    coalesce(commission_stats.pending_amount, 0) as "pendingAmount",
                    coalesce(commission_stats.earned_amount, 0) as "earnedAmount",
                    coalesce(commission_stats.refused_amount, 0) as "refusedAmount"
            from (
                select campaign_id
                from participations
                where campaign_id in (:ids)
                union
                select campaign_id
                from commissions
                where campaign_id in (:ids)
            ) campaign_stats
            left join (
                select participations.campaign_id,
                       count(*) filter (where clicks.billable = true) as billable_clicks,
                       count(*) filter (where clicks.billable = false) as non_billable_clicks
                from participations
                join clicks on clicks.participation_id = participations.id
                where participations.campaign_id in (:ids)
                group by participations.campaign_id
            ) click_stats on click_stats.campaign_id = campaign_stats.campaign_id
            left join (
                select participations.campaign_id, count(*) as conversions
                from participations
                join clicks on clicks.participation_id = participations.id
                join conversions on conversions.click_id = clicks.click_id
                where participations.campaign_id in (:ids)
                group by participations.campaign_id
            ) conversion_stats on conversion_stats.campaign_id = campaign_stats.campaign_id
            left join (
                select campaign_id,
                       count(*) filter (where status = 'EN_ATTENTE') as pending_commissions,
                       count(*) filter (where status = 'VALIDEE') as validated_commissions,
                       count(*) filter (where status = 'REFUSEE') as refused_commissions,
                       coalesce(
                            sum(amount) filter (where status = 'EN_ATTENTE'), 0
                        ) as pending_amount,

                        coalesce(
                            sum(amount) filter (where status = 'VALIDEE'), 0
                        ) as earned_amount,

                        coalesce(
                            sum(amount) filter (where status = 'REFUSEE'), 0
                        ) as refused_amount
                from commissions
                where campaign_id in (:ids)
                group by campaign_id
            ) commission_stats on commission_stats.campaign_id = campaign_stats.campaign_id
            """, nativeQuery = true)
    List<DashboardStatsProjection> findCampaignStats(
            @Param("ids") List<Long> campaignIds);
}