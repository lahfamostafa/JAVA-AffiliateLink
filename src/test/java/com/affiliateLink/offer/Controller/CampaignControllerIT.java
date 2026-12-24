package com.affiliateLink.offer.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.affiliateLink.AuthenticatedMvcSupport;
import com.affiliateLink.exception.CampaignAlreadyExistsException;
import com.affiliateLink.exception.CampaignNotExistsException;
import com.affiliateLink.exception.OfferNotExistsException;
import com.affiliateLink.offer.Entity.CampaignStatus;
import com.affiliateLink.offer.PayoutModel;
import com.affiliateLink.offer.Service.CampaignService;
import com.affiliateLink.offer.dto.CampaignRequest;
import com.affiliateLink.offer.dto.CampaignResponse;
import com.affiliateLink.offer.dto.CampaignStatusRequest;
import com.affiliateLink.profile.Entity.ProfileRole;

import tools.jackson.databind.ObjectMapper;

// Test de la couche Web pour CampaignController (avec CampaignService mocké)
@WebMvcTest(CampaignController.class)
class CampaignControllerIT extends AuthenticatedMvcSupport {

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CampaignService campaignService;

    @Test
    void creerCampagneValideDoitReussir() throws Exception {
        // Given
        // Remarque : CampaignController.createCampaign() n'a pas @ResponseStatus(CREATED), il renvoie donc 200 OK
        CampaignRequest request = new CampaignRequest(
                "Campagne Eté", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("500.00"), PayoutModel.CPC, new BigDecimal("1.50")
        );
        CampaignResponse response = new CampaignResponse(
                1L, 10L, "Campagne Eté", request.startDate(), request.endDate(),
                request.budget(), PayoutModel.CPC, request.payoutValue(), CampaignStatus.DRAFT
        );
        when(campaignService.create(eq(10L), any(CampaignRequest.class))).thenReturn(response);

        // When / Then
        mockMvc.perform(post("/api/offres/10/campaigns").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void creerCampagneInvalideDoitRetourner400() throws Exception {
        // Given : champs null et budget à 0
        CampaignRequest invalid = new CampaignRequest(null, null, null, BigDecimal.ZERO, null, null);

        // When / Then
        mockMvc.perform(post("/api/offres/10/campaigns").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.budget").exists());
    }

    @Test
    void offreOuCampagneInexistanteDoitRetourner404() throws Exception {
        // Given
        CampaignRequest request = new CampaignRequest(
                "C1", LocalDate.now(), LocalDate.now().plusDays(5),
                new BigDecimal("100.00"), PayoutModel.CPL, new BigDecimal("2.00")
        );
        when(campaignService.create(eq(404L), any(CampaignRequest.class)))
                .thenThrow(new OfferNotExistsException("L'offre n'existe pas!"));
        doThrow(new CampaignNotExistsException("Cette campagne n'existe pas"))
                .when(campaignService).updateStatus(eq(999L), any(CampaignStatusRequest.class));

        // When / Then
        mockMvc.perform(post("/api/offres/404/campaigns").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("L'offre n'existe pas!"));

        mockMvc.perform(patch("/api/campaigns/999/status").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CampaignStatusRequest(CampaignStatus.ACTIVE))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cette campagne n'existe pas"));
    }

    @Test
    void campagneEnDoublonDoitRetourner409() throws Exception {
        // Given
        CampaignRequest request = new CampaignRequest(
                "Doublon", LocalDate.now(), LocalDate.now().plusDays(5),
                new BigDecimal("100.00"), PayoutModel.CPC, new BigDecimal("1.00")
        );
        when(campaignService.create(eq(10L), any(CampaignRequest.class)))
                .thenThrow(new CampaignAlreadyExistsException("Une campagne avec ce nom existe déjà pour cette offre"));

        // When / Then
        mockMvc.perform(post("/api/offres/10/campaigns").header("Authorization", bearer(ProfileRole.ADVERTISER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Une campagne avec ce nom existe déjà pour cette offre"));
    }
}
