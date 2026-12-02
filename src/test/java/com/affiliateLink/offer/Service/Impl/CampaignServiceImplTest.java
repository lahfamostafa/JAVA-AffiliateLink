package com.affiliateLink.offer.Service.Impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.affiliateLink.exception.CampaignStatusException;
import com.affiliateLink.offer.Entity.Campaign;
import com.affiliateLink.offer.Entity.CampaignStatus;
import com.affiliateLink.offer.Entity.Offer;
import com.affiliateLink.offer.Entity.PayoutModel;
import com.affiliateLink.offer.Repository.CampaignRepository;
import com.affiliateLink.offer.Service.OfferService;
import com.affiliateLink.offer.dto.CampaignStatusRequest;

@ExtendWith(MockitoExtension.class)
class CampaignServiceImplTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private OfferService offerService;

    @InjectMocks
    private CampaignServiceImpl campaignService;

    private Campaign creerCampagne(Long offerId, CampaignStatus statut) {
        Offer offre = new Offer(1L, "Offre", "Desc", "https://example.com", "Tech", Set.of());
        offre.setId(offerId);

        Campaign campagne = new Campaign(
                "Campagne Test",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("500.00"),
                PayoutModel.CPC,
                new BigDecimal("1.00"),
                offre
        );
        if (statut == CampaignStatus.ACTIVE) {
            campagne.activate();
        } else if (statut == CampaignStatus.PAUSED) {
            campagne.activate();
            campagne.pause();
        } else if (statut == CampaignStatus.ENDED) {
            campagne.activate();
            campagne.end();
        }
        return campagne;
    }

    @ParameterizedTest(name = "Service transition autorisée : {0} -> {1}")
    @CsvSource({
            "DRAFT, ACTIVE",
            "PAUSED, ACTIVE",
            "ACTIVE, PAUSED",
            "ACTIVE, ENDED",
            "PAUSED, ENDED"
    })
    void updateStatusDoitAppliquerLesTransitionsAutorisees(CampaignStatus depart, CampaignStatus cible) {
        // Given
        Campaign campagne = creerCampagne(10L, depart);
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campagne));
        if (cible == CampaignStatus.ACTIVE) {
            when(campaignRepository.findByOffer_IdAndStatus(10L, CampaignStatus.ACTIVE)).thenReturn(Optional.empty());
        }

        // When
        campaignService.updateStatus(1L, new CampaignStatusRequest(cible));

        // Then
        assertThat(campagne.getStatus()).isEqualTo(cible);
    }

    @ParameterizedTest(name = "Service transition interdite : {0} -> {1}")
    @CsvSource({
            "ACTIVE, ACTIVE",
            "ENDED, ACTIVE",
            "DRAFT, PAUSED",
            "DRAFT, ENDED",
            "ACTIVE, DRAFT",
            "PAUSED, DRAFT"
    })
    void updateStatusDoitRefuserLesTransitionsInterdites(CampaignStatus depart, CampaignStatus cible) {
        // Given
        Campaign campagne = creerCampagne(10L, depart);
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campagne));
        if (cible == CampaignStatus.ACTIVE) {
            when(campaignRepository.findByOffer_IdAndStatus(10L, CampaignStatus.ACTIVE)).thenReturn(Optional.empty());
        }

        // When / Then
        assertThatThrownBy(() -> campaignService.updateStatus(1L, new CampaignStatusRequest(cible)))
                .isInstanceOf(CampaignStatusException.class);
        assertThat(campagne.getStatus()).isEqualTo(depart);
    }

    @Test
    void activerUneCampagneDoitMettreEnPauseLaCampagneActiveDeLaMemeOffre() {
        // Given : une campagne C1 déjà ACTIVE et une campagne C2 en DRAFT sur la même offre (id 10)
        // On utilise spy() pour simuler des IDs différents car Campaign n'a pas de setId()
        Campaign c1Active = spy(creerCampagne(10L, CampaignStatus.ACTIVE));
        Campaign c2Draft = spy(creerCampagne(10L, CampaignStatus.DRAFT));
        when(c1Active.getId()).thenReturn(1L);
        when(c2Draft.getId()).thenReturn(2L);

        when(campaignRepository.findById(2L)).thenReturn(Optional.of(c2Draft));
        when(campaignRepository.findByOffer_IdAndStatus(10L, CampaignStatus.ACTIVE)).thenReturn(Optional.of(c1Active));

        // When : on active C2
        campaignService.updateStatus(2L, new CampaignStatusRequest(CampaignStatus.ACTIVE));

        // Then : C1 passe automatiquement en PAUSED et C2 devient ACTIVE
        assertThat(c1Active.getStatus()).isEqualTo(CampaignStatus.PAUSED);
        assertThat(c2Draft.getStatus()).isEqualTo(CampaignStatus.ACTIVE);
    }

    @Test
    void pauseActiveCampaignsByAdvertiserDoitMettreToutesSesCampagnesEnPaused() {
        // Given : deux campagnes actives pour l'advertiser 50
        Campaign c1 = creerCampagne(10L, CampaignStatus.ACTIVE);
        Campaign c2 = creerCampagne(11L, CampaignStatus.ACTIVE);
        when(campaignRepository.findByOffer_AdvertiserIdAndStatus(50L, CampaignStatus.ACTIVE))
                .thenReturn(List.of(c1, c2));

        // When
        campaignService.pauseActiveCampaignsByAdvertiser(50L);

        // Then
        assertThat(c1.getStatus()).isEqualTo(CampaignStatus.PAUSED);
        assertThat(c2.getStatus()).isEqualTo(CampaignStatus.PAUSED);
    }
}
