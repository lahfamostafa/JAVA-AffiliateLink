package com.affiliateLink.affiliate.Service.Impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.affiliateLink.affiliate.Entity.Participation;
import com.affiliateLink.affiliate.Repository.AffiliateClickRepository;
import com.affiliateLink.affiliate.Repository.CommissionRepository;
import com.affiliateLink.affiliate.Repository.ParticipationRepository;
import com.affiliateLink.affiliate.Service.IpAddressHasher;
import com.affiliateLink.affiliate.dto.ClickRedirectData;
import com.affiliateLink.offer.CampaignApi;
import com.affiliateLink.offer.CampaignParticipationData;
import com.affiliateLink.offer.CampaignPayoutData;
import com.affiliateLink.offer.PayoutModel;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

/**
 * Test unitaire vérifiant que le compteur Micrometer "affiliate.clicks" est bien incrémenté
 * à chaque clic d'affiliation, sans modifier les règles métier.
 */
@ExtendWith(MockitoExtension.class)
class ClickTrackingServiceImplTest {

    @Mock
    private ParticipationRepository participationRepository;

    @Mock
    private AffiliateClickRepository clickRepository;

    @Mock
    private CampaignApi campaignApi;

    @Mock
    private IpAddressHasher ipAddressHasher;

    @Mock
    private CommissionRepository commissionRepository;

    @Test
    void recordClickShouldIncrementCustomAffiliateClicksCounter() {
        // Given : un registre Micrometer en mémoire (SimpleMeterRegistry) et des mocks métier
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        ClickTrackingServiceImpl service = new ClickTrackingServiceImpl(
                participationRepository,
                clickRepository,
                campaignApi,
                ipAddressHasher,
                commissionRepository,
                meterRegistry
        );

        Participation participation = new Participation(10L, 20L, "CODE123");
        when(participationRepository.findActiveByAffiliateCodeForUpdate("CODE123"))
                .thenReturn(Optional.of(participation));
        when(campaignApi.findById(20L))
                .thenReturn(Optional.of(new CampaignParticipationData(20L, true, "https://landing.example.com")));
        when(campaignApi.findPayoutData(20L))
                .thenReturn(Optional.of(new CampaignPayoutData(20L, 1L, PayoutModel.CPL, new BigDecimal("5.00"), new BigDecimal("100.00"))));
        when(ipAddressHasher.hash("127.0.0.1")).thenReturn("hashed-ip");
        when(clickRepository.existsByParticipationIdAndIpHashAndBillableTrueAndClickedAtAfter(any(), eq("hashed-ip"), any()))
                .thenReturn(false)
                .thenReturn(true);

        // When : 1er clic facturable puis 2e clic non facturable (doublon dans la fenêtre de 10 min)
        ClickRedirectData first = service.recordClick("CODE123", "127.0.0.1");
        ClickRedirectData second = service.recordClick("CODE123", "127.0.0.1");

        // Then : la redirection est retournée et les deux compteurs sont incrémentés
        assertThat(first.landingUrl()).isEqualTo("https://landing.example.com");
        assertThat(second.landingUrl()).isEqualTo("https://landing.example.com");
        assertThat(meterRegistry.get("affiliate.clicks").tag("billable", "true").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.get("affiliate.clicks").tag("billable", "false").counter().count()).isEqualTo(1.0);
    }
}
