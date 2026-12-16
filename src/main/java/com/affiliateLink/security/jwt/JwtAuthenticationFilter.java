package com.affiliateLink.security.jwt;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.affiliateLink.security.auth.service.ProfileUserDetails;
import com.affiliateLink.security.auth.service.ProfileUserDetailsService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final ProfileUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            ProfileUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        Claims claims;

        try {
            claims = jwtService.extractClaims(token);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT invalide sur {} {}: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    ex.getClass().getSimpleName());

            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        String email = claims.getSubject();

        if (email == null || email.isBlank()) {
            log.warn("JWT sans subject sur {} {}",
                    request.getMethod(),
                    request.getRequestURI());

            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            ProfileUserDetails userDetails;

            try {
                userDetails = (ProfileUserDetails)
                        userDetailsService.loadUserByUsername(email);
            } catch (UsernameNotFoundException ex) {
                log.warn("JWT associé à un profil introuvable sur {} {}",
                        request.getMethod(),
                        request.getRequestURI());

                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            if (userDetails.isEnabled()) {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                log.warn("JWT associé à un profil désactivé sur {} {}",
                        request.getMethod(),
                        request.getRequestURI());

                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}