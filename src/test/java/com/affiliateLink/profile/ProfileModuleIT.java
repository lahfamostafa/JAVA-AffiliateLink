package com.affiliateLink.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.affiliateLink.profile.Service.AdvertiserService;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.dto.AdvertiserRequest;

// @ApplicationModuleTest démarre uniquement le module "profile" et capture ses événements Modulith
@ApplicationModuleTest
class ProfileModuleIT {

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AdvertiserService advertiserService;

    @Autowired
    private ProfileService profileService;

    @Test
    void suspensionPublieProfileSuspendedMaisActivationNePublieRien(AssertablePublishedEvents events) {
        // Given : un advertiser créé (statut PENDING)
        String email = "mod-" + UUID.randomUUID() + "@mostafa.com";
        Mockito.when(passwordEncoder.encode("TestPassword1!")).thenReturn("encoded-test-password");
        var advertiser = advertiserService.save(new AdvertiserRequest(email, "TestPassword1!", "Acme", "Tech", null));

        // When : activation (PENDING -> ACTIVE)
        profileService.changeStatus(advertiser.id());

        // Then : aucun événement ProfileSuspended publié
        assertThat(events.ofType(ProfileSuspended.class)).isEmpty();

        // When : suspension (ACTIVE -> SUSPENDED)
        profileService.changeStatus(advertiser.id());

        // Then : l'événement ProfileSuspended est bien publié avec l'id du profil
        assertThat(events.ofType(ProfileSuspended.class))
                .containsExactly(new ProfileSuspended(advertiser.id()));
    }
}
