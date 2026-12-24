package com.affiliateLink.profile.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.affiliateLink.AuthenticatedMvcSupport;
import com.affiliateLink.exception.EmailAlreadyExistsException;
import com.affiliateLink.exception.ProfileNotFoundException;
import com.affiliateLink.profile.Entity.ProfileRole;
import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.Service.AdminService;
import com.affiliateLink.profile.Service.AdvertiserService;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.Service.PublisherService;
import com.affiliateLink.profile.dto.AdvertiserRequest;
import com.affiliateLink.security.auth.controller.AuthController;
import com.affiliateLink.security.auth.dto.RegisterResponse;
import com.affiliateLink.security.auth.service.AuthService;

import tools.jackson.databind.ObjectMapper;

// @WebMvcTest ne démarre que la couche Web (contrôleur + GlobalExceptionHandler), sans base de données.
@WebMvcTest({ProfileController.class, AuthController.class})
class ProfileControllerIT extends AuthenticatedMvcSupport {

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper; // Convertit les objets Java en JSON

    // @MockitoBean remplace les vrais services par des mocks dans le contexte Spring
    @MockitoBean
    private PublisherService publisherService;

    @MockitoBean
    private AdvertiserService advertiserService;

    @MockitoBean
    private ProfileService profileService;

    @Test
    void creerAdvertiserDoitRetourner201AvecStatutPending() throws Exception {
        // Given
        AdvertiserRequest request = new AdvertiserRequest("adv@example.com", "TestPassword1!", "Acme", "Tech", "https://acme.com");
        var saved = new RegisterResponse(1L, request.email(), "ADVERTISER", "PENDING");
        when(authService.registerAdvertiser(any(AdvertiserRequest.class))).thenReturn(saved);

        // When / Then
        mockMvc.perform(post("/api/auth/register/advertiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value(ProfileStatus.PENDING.name()));
    }

    @Test
    void creerAdvertiserInvalideDoitRetourner400() throws Exception {
        // Given : email invalide et nom d'entreprise vide
        AdvertiserRequest invalid = new AdvertiserRequest("email-invalide", "TestPassword1!", "", null, null);

        // When / Then : GlobalExceptionHandler renvoie 400 avec les détails par champ
        mockMvc.perform(post("/api/auth/register/advertiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.email").exists());
    }

    @Test
    void profilInexistantDoitRetourner404() throws Exception {
        // Given
        when(advertiserService.getAdvertiser(999L)).thenReturn(Optional.empty());
        doThrow(new ProfileNotFoundException("Profil introuvable avec l'id : 999"))
                .when(profileService).changeStatus(999L);

        // When / Then : GET renvoie 404 et PATCH renvoie 404 avec message d'erreur
        mockMvc.perform(get("/api/advertisers/999").header("Authorization", bearer(ProfileRole.ADMIN)))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/admin/profiles/999/status").header("Authorization", bearer(ProfileRole.ADMIN)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Profil introuvable avec l'id : 999"));
    }

    @Test
    void emailDejaUtiliseDoitRetourner409() throws Exception {
        // Given
        AdvertiserRequest request = new AdvertiserRequest("dup@example.com", "TestPassword1!", "Acme", "Tech", null);
        when(authService.registerAdvertiser(any(AdvertiserRequest.class)))
                .thenThrow(new EmailAlreadyExistsException("Cette adresse e-mail est déjà utilisée."));

        // When / Then
        mockMvc.perform(post("/api/auth/register/advertiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cette adresse e-mail est déjà utilisée."));
    }
}
