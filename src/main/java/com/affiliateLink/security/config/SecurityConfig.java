package com.affiliateLink.security.config;

import com.affiliateLink.security.auth.service.ProfileUserDetails;
import com.affiliateLink.security.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Inscription et authentification publiques
                .requestMatchers(HttpMethod.POST,
                    "/api/auth/register/advertiser",
                        "/api/auth/register/publisher",
                        "/api/advertisers",
                        "/api/publishers",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        "/api/auth/logout"
                ).permitAll()

                // Redirection publique
                .requestMatchers(HttpMethod.GET, "/r/{code}").permitAll()

                // Administration
                .requestMatchers(HttpMethod.PATCH,
                        "/api/admin/profiles/{id}/status"
                ).hasRole("ADMIN")

                // Gestion des offres
                .requestMatchers(HttpMethod.POST,
                        "/api/offres",
                        "/api/offres/{offerId}/campaigns",
                        "/api/v1/postbacks"
                ).hasRole("ADVERTISER")

                .requestMatchers(HttpMethod.PUT,
                        "/api/offres/{id}"
                ).hasRole("ADVERTISER")

                // Participations aux campagnes
                .requestMatchers(HttpMethod.POST,
                        "/api/campaigns/{id}/participations"
                ).hasRole("PUBLISHER")

                // Changement du statut des campagnes
                .requestMatchers(HttpMethod.PATCH,
                        "/api/campaigns/{id}/status"
                ).hasRole("ADVERTISER")

                // Consultation des profils : ADMIN ou propriétaire
                .requestMatchers(HttpMethod.GET,
                        "/api/advertisers/{id}",
                        "/api/publishers/{id}"
                ).access(adminOrProfileOwner())

                // Liste des profils : ADMIN uniquement
                .requestMatchers(HttpMethod.GET,
                        "/api/publishers",
                        "/api/advertisers"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.HEAD,
                        "/api/publishers",
                        "/api/advertisers"
                ).hasRole("ADMIN")

                // Tous les autres endpoints nécessitent une authentification
                .anyRequest().authenticated()
            )
            .addFilterBefore(
                    jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider){
        return new ProviderManager(List.of(authenticationProvider));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private AuthorizationManager<RequestAuthorizationContext> adminOrProfileOwner() {

        return (authentication, context) -> {

            Authentication currentUser = authentication.get();

            String requestedId = context.getVariables().get("id");

            ProfileUserDetails user = (ProfileUserDetails) currentUser.getPrincipal();

            boolean isAdmin = currentUser.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            boolean isOwner = user.getId().toString().equals(requestedId);

            boolean allowed = isAdmin || isOwner;

            return new AuthorizationDecision(allowed);
        };
    }
}