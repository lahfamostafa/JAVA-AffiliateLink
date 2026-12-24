package com.affiliateLink;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.affiliateLink.offer.Entity.CampaignStatus;
import com.affiliateLink.offer.PayoutModel;
import com.affiliateLink.offer.dto.CampaignRequest;
import com.affiliateLink.offer.dto.CampaignResponse;
import com.affiliateLink.offer.dto.CampaignStatusRequest;
import com.affiliateLink.offer.dto.OfferRequest;
import com.affiliateLink.offer.dto.OfferResponse;
import com.affiliateLink.profile.Entity.Admin;
import com.affiliateLink.profile.Repository.ProfileRepository;
import com.affiliateLink.profile.dto.AdvertiserRequest;
import com.affiliateLink.security.auth.service.ProfileUserDetailsService;
import com.affiliateLink.security.jwt.JwtService;

import jakarta.servlet.Filter;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// Test d'intégration complet : démarre toute l'application Spring Boot + PostgreSQL (Testcontainers), sans aucun mock.
@SpringBootTest
@AutoConfigureMockMvc
class AffiliateLinkIntegrationIT {
    protected MockMvc mockMvc;

    // Le filtre JWT fait déjà partie de la chaîne Spring Security.
    @org.junit.jupiter.api.BeforeEach
    void configurerMvc(@Autowired WebApplicationContext context) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProfileRepository profiles;

    @Autowired
    private JwtService jwt;

    @Autowired
    private ProfileUserDetailsService users;

    private String adminToken;

    @org.junit.jupiter.api.BeforeEach
    void creerAdmin() {
        var admin = profiles.save(new Admin(
                UUID.randomUUID() + "@example.com", "unused"));
        adminToken = token(admin.getId());
    }

    private String token(Long id) {
        return "Bearer " + jwt.generateToken(users.loadUserById(id));
    }

    private Long inscrireAdvertiser(String email) throws Exception {
        AdvertiserRequest request = new AdvertiserRequest(email, "TestPassword1!", "Acme", "Tech", "https://acme.com");
        MvcResult result = mockMvc.perform(post("/api/auth/register/advertiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    @Test
    void inscriptionAdvertiserPuisConsultationProfil() throws Exception {
        // Given : un email unique pour ne pas dépendre des autres tests
        String email = "adv-" + UUID.randomUUID() + "@example.com";

        // When : inscription
        Long id = inscrireAdvertiser(email);

        // Then : consultation du profil
        mockMvc.perform(get("/api/advertisers/{id}", id).header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void doubleInscriptionMemeEmailDoitRetourner409() throws Exception {
        // Given
        String email = "dup-" + UUID.randomUUID() + "@example.com";
        inscrireAdvertiser(email);
        AdvertiserRequest doublon = new AdvertiserRequest(email, "TestPassword1!", "Autre", "Tech", null);

        // When / Then
        mockMvc.perform(post("/api/auth/register/advertiser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doublon)))
                .andExpect(status().isConflict());
    }

    @Test
    void parcoursCampagneCreationOffreEtDeuxCampagnesAvecActivationsSuccessives() throws Exception {
        // Given : un advertiser inscrit puis activé (PENDING -> ACTIVE)
        Long advertiserId = inscrireAdvertiser("camp-" + UUID.randomUUID() + "@example.com");
        mockMvc.perform(patch("/api/admin/profiles/{id}/status", advertiserId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        // Création de l'offre
        OfferRequest offerRequest = new OfferRequest(
                "Offre " + UUID.randomUUID(), "Desc", "https://ex.com", "Tech", Set.of("Cloud")
        );
        MvcResult offerRes = mockMvc.perform(post("/api/offres").header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(offerRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        OfferResponse offre = objectMapper.readValue(offerRes.getResponse().getContentAsString(), OfferResponse.class);

        // Création de deux campagnes C1 et C2 sur la même offre
        CampaignRequest c1Req = new CampaignRequest(
                "Campagne 1", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("500.00"), PayoutModel.CPC, new BigDecimal("1.00")
        );
        CampaignRequest c2Req = new CampaignRequest(
                "Campagne 2", LocalDate.now(), LocalDate.now().plusDays(15),
                new BigDecimal("800.00"), PayoutModel.CPL, new BigDecimal("3.00")
        );

        MvcResult c1Res = mockMvc.perform(post("/api/offres/{id}/campaigns", offre.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(c1Req)))
                .andExpect(status().isOk())
                .andReturn();
        CampaignResponse c1 = objectMapper.readValue(c1Res.getResponse().getContentAsString(), CampaignResponse.class);

        MvcResult c2Res = mockMvc.perform(post("/api/offres/{id}/campaigns", offre.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(c2Req)))
                .andExpect(status().isOk())
                .andReturn();
        CampaignResponse c2 = objectMapper.readValue(c2Res.getResponse().getContentAsString(), CampaignResponse.class);

        // When : activation de C1 puis activation de C2
        mockMvc.perform(patch("/api/campaigns/{id}/status", c1.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CampaignStatusRequest(CampaignStatus.ACTIVE))))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/api/campaigns/{id}/status", c2.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CampaignStatusRequest(CampaignStatus.ACTIVE))))
                .andExpect(status().isNoContent());

        // Then : C2 est ACTIVE et C1 a été mise en PAUSED
        MvcResult activeRes = mockMvc.perform(get("/api/campaigns").header("Authorization", adminToken).param("status", "ACTIVE")).andReturn();
        CampaignResponse[] actives = objectMapper.readValue(activeRes.getResponse().getContentAsString(), CampaignResponse[].class);
        assertThat(actives).extracting(CampaignResponse::id).contains(c2.id()).doesNotContain(c1.id());

        MvcResult pausedRes = mockMvc.perform(get("/api/campaigns").header("Authorization", adminToken).param("status", "PAUSED")).andReturn();
        CampaignResponse[] paused = objectMapper.readValue(pausedRes.getResponse().getContentAsString(), CampaignResponse[].class);
        assertThat(paused).extracting(CampaignResponse::id).contains(c1.id());
    }

    @Test
    void suspensionAdvertiserDoitMettreSesCampagnesActivesEnPaused() throws Exception {
        // Given : advertiser actif + offre + campagne active
        Long advertiserId = inscrireAdvertiser("susp-" + UUID.randomUUID() + "@example.com");
        mockMvc.perform(patch("/api/admin/profiles/{id}/status", advertiserId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        OfferRequest offerReq = new OfferRequest(
                "Offre Suspend " + UUID.randomUUID(), "Desc", "https://ex.com", "Tech", Set.of()
        );
        MvcResult offerRes = mockMvc.perform(post("/api/offres").header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(offerReq)))
                .andExpect(status().isCreated())
                .andReturn();
        OfferResponse offre = objectMapper.readValue(offerRes.getResponse().getContentAsString(), OfferResponse.class);

        CampaignRequest campReq = new CampaignRequest(
                "Campagne Active", LocalDate.now(), LocalDate.now().plusDays(10),
                new BigDecimal("300.00"), PayoutModel.CPC, new BigDecimal("1.00")
        );
        MvcResult campRes = mockMvc.perform(post("/api/offres/{id}/campaigns", offre.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(campReq)))
                .andExpect(status().isOk())
                .andReturn();
        CampaignResponse camp = objectMapper.readValue(campRes.getResponse().getContentAsString(), CampaignResponse.class);

        mockMvc.perform(patch("/api/campaigns/{id}/status", camp.id()).header("Authorization", token(advertiserId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CampaignStatusRequest(CampaignStatus.ACTIVE))))
                .andExpect(status().isNoContent());

        // When : on suspend l'advertiser (ACTIVE -> SUSPENDED)
        mockMvc.perform(patch("/api/admin/profiles/{id}/status", advertiserId).header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        // Then : le listener met la campagne en PAUSED de façon asynchrone
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            MvcResult pausedRes = mockMvc.perform(get("/api/campaigns").header("Authorization", adminToken).param("status", "PAUSED")).andReturn();
            CampaignResponse[] paused = objectMapper.readValue(pausedRes.getResponse().getContentAsString(), CampaignResponse[].class);
            assertThat(paused).extracting(CampaignResponse::id).contains(camp.id());
        });
    }
}
