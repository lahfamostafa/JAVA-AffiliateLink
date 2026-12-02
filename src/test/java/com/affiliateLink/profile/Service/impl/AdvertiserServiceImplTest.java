package com.affiliateLink.profile.Service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.affiliateLink.exception.EmailAlreadyExistsException;
import com.affiliateLink.profile.Entity.Advertiser;
import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.Repository.AdvertiserRepository;
import com.affiliateLink.profile.Repository.ProfileRepository;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.dto.AdvertiserRequest;

@ExtendWith(MockitoExtension.class)
class AdvertiserServiceImplTest {

    @Mock
    private AdvertiserRepository advertiserRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private ProfileService profileService;

    @InjectMocks
    private AdvertiserServiceImpl advertiserService;

    @Test
    void creationAdvertiserDoitSauvegarderAvecStatutPending() {
        // Given : une demande valide
        AdvertiserRequest request = new AdvertiserRequest("adv@example.com", "Acme", "Tech", "https://acme.com");
        // Quand save() est appelé, on renvoie simplement l'objet passé en paramètre
        when(profileRepository.save(any(Advertiser.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Advertiser resultat = advertiserService.save(request);

        // Then
        verify(profileService).validateEmailAvailability("adv@example.com");
        assertThat(resultat.getStatus()).isEqualTo(ProfileStatus.PENDING);
        assertThat(resultat.getEmail()).isEqualTo("adv@example.com");
    }

    @Test
    void creationAvecEmailExistantDoitRefuserEtNeRienSauvegarder() {
        // Given : validateEmailAvailability lève une exception de doublon
        AdvertiserRequest request = new AdvertiserRequest("dup@example.com", "Acme", "Tech", null);
        doThrow(new EmailAlreadyExistsException("Cette adresse e-mail est déjà utilisée."))
                .when(profileService).validateEmailAvailability("dup@example.com");

        // When / Then : l'exception est levée et save() n'est jamais appelé
        assertThatThrownBy(() -> advertiserService.save(request))
                .isInstanceOf(EmailAlreadyExistsException.class);
        verify(profileRepository, never()).save(any());
    }
}
