package com.affiliateLink.offer.Repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import com.affiliateLink.offer.Entity.Campaign;
import com.affiliateLink.offer.Entity.CampaignStatus;
import com.affiliateLink.offer.Entity.Offer;
import com.affiliateLink.offer.Entity.PayoutModel;

// Test de CampaignRepository + contraintes SQL CHECK de Flyway (rémunération et dates)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CampaignRepositoryIT {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private OfferRepository offerRepository;

    private Offer creerOffre(Long advertiserId, String titre) {
        return offerRepository.saveAndFlush(
                new Offer(advertiserId, titre, "Desc", "https://example.com", "Tech", Set.of())
        );
    }

    @Test
    void requetesDeriveesDoiventRetournerLesCampagnesAttendues() {
        // Given
        Offer offre = creerOffre(100L, "Offre Repo");
        Campaign active = new Campaign(
                "Campagne Active", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("500.00"), PayoutModel.CPC, new BigDecimal("1.50"), offre
        );
        active.activate();
        campaignRepository.saveAndFlush(active);

        // When / Then
        assertThat(campaignRepository.existsByOffer_IdAndNameIgnoreCase(offre.getId(), "campagne active")).isTrue();
        assertThat(campaignRepository.findByOffer_IdAndStatus(offre.getId(), CampaignStatus.ACTIVE)).isPresent();
        assertThat(campaignRepository.findByOffer_AdvertiserIdAndStatus(100L, CampaignStatus.ACTIVE)).hasSize(1);
    }

    // Vérifie les règles de rémunération autorisées en base PostgreSQL
    @ParameterizedTest(name = "Rémunération valide : {0} = {1}")
    @CsvSource({
            "CPC, 0.50",
            "CPL, 10.00",
            "CPA_FIXED, 25.00",
            "CPA_PERCENT, 15.00",
            "CPA_PERCENT, 100.00"
    })
    void reglesRemunerationValidesDoiventEtreAcceptees(PayoutModel model, BigDecimal valeur) {
        // Given
        Offer offre = creerOffre(1L, "Offre " + model + " " + valeur);
        Campaign campagne = new Campaign(
                "Camp " + model, LocalDate.now(), LocalDate.now().plusDays(5),
                new BigDecimal("100.00"), model, valeur, offre
        );

        // When
        Campaign saved = campaignRepository.saveAndFlush(campagne);

        // Then
        assertThat(saved.getId()).isNotNull();
    }

    // Vérifie les règles de rémunération interdites par les contraintes SQL (CHECK)
    @ParameterizedTest(name = "Rémunération invalide : {0} = {1}")
    @CsvSource({
            "CPC, 0.00",
            "CPL, -1.00",
            "CPA_FIXED, 0.00",
            "CPA_PERCENT, 0.00",
            "CPA_PERCENT, 101.00"
    })
    void reglesRemunerationInvalidesDoiventEtreRefusees(PayoutModel model, BigDecimal valeur) {
        // Given
        Offer offre = creerOffre(1L, "Offre Invalide " + model + " " + valeur);
        Campaign campagne = new Campaign(
                "Camp Invalide", LocalDate.now(), LocalDate.now().plusDays(5),
                new BigDecimal("100.00"), model, valeur, offre
        );

        // When / Then
        assertThatThrownBy(() -> campaignRepository.saveAndFlush(campagne))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void dateDeFinAvantDateDeDebutDoitEtreRefuseeEnBase() {
        // Given : date de fin avant la date de début
        Offer offre = creerOffre(1L, "Offre Dates Invalides");
        LocalDate debut = LocalDate.now();
        Campaign campagne = new Campaign(
                "Dates Invalides", debut, debut.minusDays(1),
                new BigDecimal("100.00"), PayoutModel.CPC, new BigDecimal("1.00"), offre
        );

        // When / Then
        assertThatThrownBy(() -> campaignRepository.saveAndFlush(campagne))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
