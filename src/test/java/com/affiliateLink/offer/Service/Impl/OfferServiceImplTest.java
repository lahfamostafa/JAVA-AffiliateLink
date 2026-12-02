package com.affiliateLink.offer.Service.Impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.affiliateLink.exception.ProfileNotFoundException;
import com.affiliateLink.offer.Entity.Offer;
import com.affiliateLink.offer.Entity.Tag;
import com.affiliateLink.offer.Repository.OfferRepository;
import com.affiliateLink.offer.Service.TagService;
import com.affiliateLink.offer.dto.OfferRequest;
import com.affiliateLink.offer.dto.OfferResponse;
import com.affiliateLink.profile.AdvertiserProfileApi;

@ExtendWith(MockitoExtension.class)
class OfferServiceImplTest {

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private AdvertiserProfileApi advertiserProfileApi;

    @Mock
    private TagService tagService;

    @InjectMocks
    private OfferServiceImpl offerService;

    @Test
    void offreDoitEtreCreeeQuandAdvertiserEstActif() {
        // Given
        OfferRequest request = new OfferRequest(
                10L, "Offre Cloud", "Description", "https://cloud.example.com", "Tech", Set.of("Cloud")
        );
        when(offerRepository.existsByAdvertiserIdAndTitle(10L, "Offre Cloud")).thenReturn(false);
        when(advertiserProfileApi.isActiveAdvertiser(10L)).thenReturn(true);
        when(tagService.getOrCreateTags(request.tags())).thenReturn(Set.of(new Tag("cloud")));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> {
            Offer saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        // When
        OfferResponse response = offerService.save(request);

        // Then
        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.title()).isEqualTo("Offre Cloud");
    }

    @Test
    void offreDoitEtreRefuseeSiAdvertiserInexistantOuNonActif() {
        // Given : l'API du module profile répond false (inexistant ou non actif)
        OfferRequest request = new OfferRequest(
                99L, "Offre Refusée", "Description", "https://example.com", "Tech", Set.of()
        );
        when(offerRepository.existsByAdvertiserIdAndTitle(99L, "Offre Refusée")).thenReturn(false);
        when(advertiserProfileApi.isActiveAdvertiser(99L)).thenReturn(false);

        // When / Then : exception levée et rien n'est sauvegardé en base
        assertThatThrownBy(() -> offerService.save(request))
                .isInstanceOf(ProfileNotFoundException.class);
        verify(offerRepository, never()).save(any());
    }
}
