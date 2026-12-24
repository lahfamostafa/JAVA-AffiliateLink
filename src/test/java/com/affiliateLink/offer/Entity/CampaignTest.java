package com.affiliateLink.offer.Entity;

import com.affiliateLink.offer.PayoutModel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.affiliateLink.exception.CampaignStatusException;

// Test unitaire de l'entité Campaign : vérifie les transitions de statut et la date de fin.
class CampaignTest {

    // Méthode utilitaire simple pour créer une campagne dans un statut de départ donné
    private Campaign creerCampagneAvecStatut(CampaignStatus statutInitial, LocalDate dateFin) {
        Offer offre = new Offer(1L, "Offre Test", "Description", "https://example.com", "Tech", Set.of());
        Campaign campagne = new Campaign(
                "Campagne Test",
                LocalDate.now().minusDays(2),
                dateFin,
                new BigDecimal("1000.00"),
                PayoutModel.CPC,
                new BigDecimal("1.50"),
                offre
        );

        // On amène la campagne jusqu'au statut initial souhaité pour le test
        if (statutInitial == CampaignStatus.ACTIVE) {
            campagne.activate();
        } else if (statutInitial == CampaignStatus.PAUSED) {
            campagne.activate();
            campagne.pause();
        } else if (statutInitial == CampaignStatus.ENDED) {
            campagne.activate();
            campagne.end();
        }
        return campagne;
    }

    // @ParameterizedTest exécute le même test pour chaque ligne du @CsvSource
    @ParameterizedTest(name = "Transition autorisée : {0} -> {1}")
    @CsvSource({
            "DRAFT, ACTIVE",
            "PAUSED, ACTIVE",
            "ACTIVE, PAUSED",
            "ACTIVE, ENDED",
            "PAUSED, ENDED"
    })
    void transitionsAutoriseesDoiventReussir(CampaignStatus depart, CampaignStatus cible) {
        // Given : une campagne valide qui se termine dans le futur
        Campaign campagne = creerCampagneAvecStatut(depart, LocalDate.now().plusDays(10));

        // When : on applique la transition vers le statut cible
        if (cible == CampaignStatus.ACTIVE) {
            campagne.activate();
        } else if (cible == CampaignStatus.PAUSED) {
            campagne.pause();
        } else if (cible == CampaignStatus.ENDED) {
            campagne.end();
        }

        // Then : le statut a bien changé
        assertThat(campagne.getStatus()).isEqualTo(cible);
    }

    @ParameterizedTest(name = "Transition interdite : {0} -> {1}")
    @CsvSource({
            "ACTIVE, ACTIVE",
            "ENDED, ACTIVE",
            "DRAFT, PAUSED",
            "PAUSED, PAUSED",
            "ENDED, PAUSED",
            "DRAFT, ENDED",
            "ENDED, ENDED"
    })
    void transitionsInterditesDoiventLeverException(CampaignStatus depart, CampaignStatus cible) {
        // Given : une campagne dans son statut de départ
        Campaign campagne = creerCampagneAvecStatut(depart, LocalDate.now().plusDays(10));

        // When / Then : la transition interdite doit lever CampaignStatusException
        assertThatThrownBy(() -> {
            if (cible == CampaignStatus.ACTIVE) {
                campagne.activate();
            } else if (cible == CampaignStatus.PAUSED) {
                campagne.pause();
            } else if (cible == CampaignStatus.ENDED) {
                campagne.end();
            }
        }).isInstanceOf(CampaignStatusException.class);

        // Le statut ne doit pas avoir changé après l'échec
        assertThat(campagne.getStatus()).isEqualTo(depart);
    }

    @Test
    void campagneAvecDateDeFinDepasseeNePeutPasEtreActivee() {
        // Given : une campagne en DRAFT mais avec une date de fin hier
        Campaign campagneExpiree = creerCampagneAvecStatut(CampaignStatus.DRAFT, LocalDate.now().minusDays(1));

        // When / Then : l'activation est refusée
        assertThatThrownBy(campagneExpiree::activate)
                .isInstanceOf(CampaignStatusException.class);
        assertThat(campagneExpiree.getStatus()).isEqualTo(CampaignStatus.DRAFT);
    }
}
