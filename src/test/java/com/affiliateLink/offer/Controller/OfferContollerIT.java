package com.affiliateLink.offer.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.affiliateLink.AuthenticatedMvcSupport;
import com.affiliateLink.exception.OfferAlreadyExistsException;
import com.affiliateLink.exception.OfferNotExistsException;
import com.affiliateLink.offer.Entity.Tag;
import com.affiliateLink.offer.Service.OfferService;
import com.affiliateLink.offer.dto.OfferRequest;
import com.affiliateLink.offer.dto.OfferResponse;
import com.affiliateLink.profile.Entity.ProfileRole;

import tools.jackson.databind.ObjectMapper;

// Test de la couche Web pour OfferContoller (avec OfferService mocké)
@WebMvcTest(OfferContoller.class)
class OfferContollerIT extends AuthenticatedMvcSupport {

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OfferService offerService;

    @Test
    void creerOffreValideDoitRetourner201() throws Exception {
        // Given
        OfferRequest request = new OfferRequest(
                "Offre Cloud", "Description", "https://cloud.example.com", "Tech", Set.of("cloud")
        );
        OfferResponse response = new OfferResponse(
                10L, 1L, "Offre Cloud", "Description", "https://cloud.example.com", "Tech",
                LocalDateTime.now(), Set.of(new Tag("cloud"))
        );
        when(offerService.save(org.mockito.ArgumentMatchers.eq(1L), any(OfferRequest.class))).thenReturn(response);

        // When / Then
        mockMvc.perform(post("/api/offres").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Offre Cloud"));
    }

    @Test
    void creerOffreInvalideDoitRetourner400() throws Exception {
        // Given : champs vides et URL invalide
        OfferRequest invalid = new OfferRequest("", "", "pas-une-url", "", Set.of());

        // When / Then
        mockMvc.perform(post("/api/offres").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.landingUrl").exists());
    }

    @Test
    void offreInexistanteDoitRetourner404() throws Exception {
        // Given
        when(offerService.findOfferId(404L))
                .thenThrow(new OfferNotExistsException("L'offre n'existe pas!"));

        // When / Then
        mockMvc.perform(get("/api/offres/404").header("Authorization", bearer(ProfileRole.ADVERTISER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("L'offre n'existe pas!"));
    }

    @Test
    void offreEnDoublonDoitRetourner409() throws Exception {
        // Given
        OfferRequest request = new OfferRequest(
                "Offre Existante", "Description", "https://example.com", "Tech", Set.of()
        );
        when(offerService.save(org.mockito.ArgumentMatchers.eq(1L), any(OfferRequest.class)))
                .thenThrow(new OfferAlreadyExistsException("Cette offre existe déjà pour cet annonceur"));

        // When / Then
        mockMvc.perform(post("/api/offres").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cette offre existe déjà pour cet annonceur"));
    }
}
