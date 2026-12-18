package com.affiliateLink;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Vérifie en conditions réelles les endpoints Actuator, la sécurité associée
 * et la disponibilité du endpoint de démonstration sous le profil "demo".
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ObservabilityDemoIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void actuatorHealthLivenessReadinessInfoAndPrometheusShouldBeAccessible() throws Exception {
        // Health + sondes Kubernetes/Docker
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("AffiliateLink"));

        // Prometheus expose les métriques JVM/HTTP
        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jvm_memory_used_bytes")))
                .andExpect(content().string(containsString("process_cpu_usage")));
    }

    @Test
    void actuatorMetricsShouldRequireAdminRole() throws Exception {
        // Anonyme -> 401
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());

        // Utilisateur non ADMIN -> 403
        mockMvc.perform(get("/actuator/metrics").with(user("adv@example.com").roles("ADVERTISER")))
                .andExpect(status().isForbidden());

        // ADMIN -> 200
        mockMvc.perform(get("/actuator/metrics").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void demoEndpointShouldWorkWhenAuthenticatedUnderDemoProfile() throws Exception {
        // Anonyme -> 401
        mockMvc.perform(get("/api/demo/slow").param("delayMs", "50"))
                .andExpect(status().isUnauthorized());

        // Authentifié sous profil demo -> 200 avec traceId
        mockMvc.perform(get("/api/demo/slow")
                        .param("delayMs", "50")
                        .with(user("adv@example.com").roles("ADVERTISER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.mode").value("demo-slow"))
                .andExpect(jsonPath("$.traceId").exists());
    }
}
