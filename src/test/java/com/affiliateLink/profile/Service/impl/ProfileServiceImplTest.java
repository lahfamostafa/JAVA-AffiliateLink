package com.affiliateLink.profile.Service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import com.affiliateLink.exception.EmailAlreadyExistsException;
import com.affiliateLink.exception.ProfileNotFoundException;
import com.affiliateLink.profile.Entity.Advertiser;
import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.ProfileSuspended;
import com.affiliateLink.profile.Repository.ProfileRepository;

// @ExtendWith(MockitoExtension.class) active @Mock et @InjectMocks sans démarrer Spring
@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    // @Mock crée de faux objets pour isoler le service de la base et de Spring
    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    // @InjectMocks injecte les mocks ci-dessus dans ProfileServiceImpl
    @InjectMocks
    private ProfileServiceImpl profileService;

    @Test
    void suspensionDunAdvertiserActifDoitPublierProfileSuspended() {
        // Given : un advertiser actif trouvé en base (simulé par Mockito)
        Advertiser advertiser = new Advertiser("adv@example.com", "encoded-test-password", "Acme", "Tech", null);
        ReflectionTestUtils.setField(advertiser, "id", 1L);
        advertiser.activate();
        when(profileRepository.findById(1L)).thenReturn(Optional.of(advertiser));

        // When : on change son statut (ACTIVE -> SUSPENDED)
        profileService.changeStatus(1L);

        // Then : il est suspendu et l'événement ProfileSuspended(1L) est publié
        assertThat(advertiser.getStatus()).isEqualTo(ProfileStatus.SUSPENDED);
        verify(eventPublisher).publishEvent(new ProfileSuspended(1L));
    }

    @Test
    void activationDunProfilNeDoitPublierAucunEvenement() {
        // Given : un advertiser en statut PENDING
        Advertiser advertiser = new Advertiser("adv@example.com", "encoded-test-password", "Acme", "Tech", null);
        ReflectionTestUtils.setField(advertiser, "id", 2L);
        when(profileRepository.findById(2L)).thenReturn(Optional.of(advertiser));

        // When : on change son statut (PENDING -> ACTIVE)
        profileService.changeStatus(2L);

        // Then : il passe à ACTIVE et aucun événement n'est publié
        assertThat(advertiser.getStatus()).isEqualTo(ProfileStatus.ACTIVE);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void changementStatutProfilInexistantDoitLeverProfileNotFoundException() {
        // Given : aucun profil trouvé pour l'id 99
        when(profileRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> profileService.changeStatus(99L))
                .isInstanceOf(ProfileNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void emailDejaUtiliseDoitLeverEmailAlreadyExistsException() {
        // Given : le repository indique que cet email existe déjà
        when(profileRepository.existsByEmail("existe@example.com")).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> profileService.validateEmailAvailability("existe@example.com"))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }
}
