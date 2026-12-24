package com.affiliateLink;

import static org.mockito.Mockito.when;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.affiliateLink.profile.Entity.ProfileRole;
import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.dto.ProfileAuthenticationData;
import com.affiliateLink.security.auth.service.ProfileUserDetails;
import com.affiliateLink.security.auth.service.ProfileUserDetailsService;
import com.affiliateLink.security.config.SecurityConfig;
import com.affiliateLink.security.jwt.JwtAuthenticationFilter;
import com.affiliateLink.security.jwt.JwtService;

import jakarta.servlet.Filter;

// Les tests MVC conservent les filtres JWT et remplacent uniquement la lecture du profil.
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class})
public abstract class AuthenticatedMvcSupport {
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
    private JwtService jwt;

    @MockitoBean
    private ProfileUserDetailsService profiles;

    protected String bearer(ProfileRole role) {
        String email = role.name().toLowerCase() + "@example.com";
        var user = new ProfileUserDetails(new ProfileAuthenticationData(
                1L, email, "unused", role, ProfileStatus.ACTIVE));
        when(profiles.loadUserByUsername(email)).thenReturn(user);
        return "Bearer " + jwt.generateToken(user);
    }
}
