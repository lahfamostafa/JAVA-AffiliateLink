package com.affiliateLink.profile.Entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

// Test unitaire de l'entité Profile : aucun Spring ni base de données ici.
class ProfileTest {

    @Test
    void nouveauProfilDoitAvoirStatutPending() {
        // Given : on instancie un nouvel advertiser et un nouveau publisher
        Advertiser advertiser = new Advertiser("adv@example.com", "encoded-test-password", "Acme", "Tech", "https://acme.com");
        Publisher publisher = new Publisher("pub@example.com", "encoded-test-password", "Ali", "Bennani", "Tech", "Bio", "MA");

        // When / Then : dès la création, le statut par défaut doit être PENDING
        assertThat(advertiser.getStatus()).isEqualTo(ProfileStatus.PENDING);
        assertThat(publisher.getStatus()).isEqualTo(ProfileStatus.PENDING);
    }

    @Test
    void activateEtSuspendDoiventChangerLeStatut() {
        // Given : un advertiser créé en PENDING
        Advertiser advertiser = new Advertiser("adv@example.com", "encoded-test-password", "Acme", "Tech", null);

        // When : on active le profil
        advertiser.activate();
        // Then : il passe à ACTIVE
        assertThat(advertiser.getStatus()).isEqualTo(ProfileStatus.ACTIVE);

        // When : on suspend le profil
        advertiser.suspend();
        // Then : il passe à SUSPENDED
        assertThat(advertiser.getStatus()).isEqualTo(ProfileStatus.SUSPENDED);
    }
}
