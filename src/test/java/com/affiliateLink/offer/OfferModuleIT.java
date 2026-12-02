package com.affiliateLink.offer;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.affiliateLink.offer.Service.CampaignService;
import com.affiliateLink.offer.Service.OfferService;
import com.affiliateLink.offer.Service.TagService;
import com.affiliateLink.profile.AdvertiserProfileApi;
import com.affiliateLink.profile.ProfileSuspended;

// @ApplicationModuleTest vérifie l'écoute de l'événement ProfileSuspended dans le module "offer"
@ApplicationModuleTest
class OfferModuleIT {

    @MockitoBean
    private AdvertiserProfileApi advertiserProfileApi;

    @MockitoBean
    private CampaignService campaignService;

    @MockitoBean
    private OfferService offerService;

    @MockitoBean
    private TagService tagService;

    @Test
    void ecouteDeProfileSuspendedDoitAppelerPauseActiveCampaignsByAdvertiser(Scenario scenario) {
        // Given : l'identifiant d'un advertiser suspendu
        Long advertiserId = 42L;

        // When : Scenario publie l'événement ProfileSuspended dans le module offer
        scenario.publish(new ProfileSuspended(advertiserId))
                .andWaitForStateChange(() -> true);

        // Then : le listener asynchrone a appelé pauseActiveCampaignsByAdvertiser(42L)
        verify(campaignService, timeout(3000)).pauseActiveCampaignsByAdvertiser(advertiserId);
    }
}
