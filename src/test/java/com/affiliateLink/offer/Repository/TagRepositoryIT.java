package com.affiliateLink.offer.Repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import com.affiliateLink.offer.Entity.Offer;
import com.affiliateLink.offer.Entity.Tag;

// Test de TagRepository avec une vraie base PostgreSQL (Testcontainers)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TagRepositoryIT {

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private OfferRepository offerRepository;

    @Test
    void findByNameJpqlDoitTrouverLeTagNormaliseEnMinuscules() {
        // Given : un tag avec majuscules et espaces (UUID pour rester indépendant des autres tests)
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        Tag tag = tagRepository.saveAndFlush(new Tag("  FinTech-" + suffixe + "  "));

        // When : on recherche via la requête JPQL @Query findByName
        Tag trouve = tagRepository.findByName("fintech-" + suffixe).orElseThrow();

        // Then : le nom a été normalisé en minuscules par @PrePersist
        assertThat(trouve.getId()).isEqualTo(tag.getId());
        assertThat(trouve.getName()).isEqualTo("fintech-" + suffixe);
    }

    @Test
    void tagEnDoublonDoitEtreRefuseEtTagDoitEtrePartageEntreOffres() {
        // Given
        String nomTag = "cloud-" + UUID.randomUUID().toString().substring(0, 8);
        Tag tagPartage = tagRepository.saveAndFlush(new Tag(nomTag));

        Offer offre1 = offerRepository.saveAndFlush(new Offer(1L, "Offre 1", "D1", "https://a.com", "Tech", Set.of(tagPartage)));
        Offer offre2 = offerRepository.saveAndFlush(new Offer(2L, "Offre 2", "D2", "https://b.com", "Tech", Set.of(tagPartage)));

        // Then : les deux offres pointent vers le même ID de tag
        assertThat(offre1.getTags()).extracting(Tag::getId).containsExactly(tagPartage.getId());
        assertThat(offre2.getTags()).extracting(Tag::getId).containsExactly(tagPartage.getId());

        // Et tenter d'insérer le même tag en majuscules doit échouer en base
        assertThatThrownBy(() -> tagRepository.saveAndFlush(new Tag(nomTag.toUpperCase())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
