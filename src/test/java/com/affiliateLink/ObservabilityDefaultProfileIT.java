package com.affiliateLink;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Vérifie que la simulation de démonstration (/api/demo/**) est totalement absente
 * lorsque le profil "demo" n'est pas activé.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ObservabilityDefaultProfileIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demoEndpointShouldNotExistWithoutDemoProfile() throws Exception {
        mockMvc.perform(get("/api/demo/slow").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }
}
