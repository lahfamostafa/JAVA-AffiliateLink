package com.affiliateLink.profile.Repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import com.affiliateLink.profile.Entity.Advertiser;
import com.affiliateLink.profile.Entity.ProfileStatus;

// @DataJpaTest charge uniquement JPA + les Repositories et annule chaque test à la fin (rollback).
// @AutoConfigureTestDatabase(replace = NONE) indique d'utiliser notre PostgreSQL Testcontainers au lieu de H2.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProfileRepositoryIT {

    @Autowired
    private ProfileRepository profileRepository;

    @Test
    void doitSauvegarderProfilEtVerifierExistsByEmail() {
        // Given
        Advertiser advertiser = new Advertiser("repo@example.com", "encoded-test-password", "Acme", "Tech", null);

        // When
        profileRepository.saveAndFlush(advertiser);

        // Then
        assertThat(profileRepository.existsByEmail("repo@example.com")).isTrue();
        assertThat(profileRepository.findByEmail("repo@example.com"))
                .isPresent()
                .get()
                .satisfies(p -> assertThat(p.getStatus()).isEqualTo(ProfileStatus.PENDING));
    }

    @Test
    void emailEnDoublonDoitEtreRefuseParLaBase() {
        // Given
        profileRepository.saveAndFlush(new Advertiser("dup@example.com", "encoded-test-password", "Acme 1", "Tech", null));
        Advertiser doublon = new Advertiser("dup@example.com", "encoded-test-password", "Acme 2", "Tech", null);

        // When / Then
        assertThatThrownBy(() -> profileRepository.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
