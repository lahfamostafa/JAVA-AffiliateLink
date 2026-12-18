package com.affiliateLink.security.auth.service;

import com.affiliateLink.profile.dto.AdvertiserResponse;
import com.affiliateLink.profile.dto.PublisherResponse;
import com.affiliateLink.security.auth.dto.LoginRequest;
import com.affiliateLink.security.auth.dto.LoginResponse;
import com.affiliateLink.security.jwt.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.micrometer.observation.annotation.Observed;

import com.affiliateLink.profile.Service.AdvertiserService;
import com.affiliateLink.profile.Service.PublisherService;
import com.affiliateLink.profile.dto.AdvertiserRequest;
import com.affiliateLink.profile.dto.PublisherRequest;
import com.affiliateLink.security.auth.dto.RegisterResponse;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final ProfileUserDetailsService userDetailsService;
    private final AdvertiserService advertiserService;
    private final PublisherService publisherService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    public AuthService(ProfileUserDetailsService userDetailsService, AdvertiserService advertiserService, PublisherService publisherService,
            AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService,
            JwtService jwtService) {
        this.userDetailsService = userDetailsService;
        this.advertiserService = advertiserService;
        this.publisherService = publisherService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse registerAdvertiser(AdvertiserRequest request) {

        AdvertiserResponse advertiser = advertiserService.save(request);

        return new RegisterResponse(
                advertiser.id(),
                advertiser.email(),
                advertiser.role(),
                advertiser.status());
    }

    @Transactional
    public RegisterResponse registerPublisher(PublisherRequest request) {

        PublisherResponse publisher = publisherService.save(request);

        return new RegisterResponse(
                publisher.id(),
                publisher.email(),
                publisher.role(),
                publisher.status());
    }

    // @Observed trace la phase d'authentification ; le log n'enregistre jamais le mot de passe ni le JWT.
    @Observed(name = "auth.login", contextualName = "authenticate-profile")
    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        ProfileUserDetails user = (ProfileUserDetails) authentication.getPrincipal();

        String accessToken = jwtService.generateToken(user);

        RefreshTokenService.IssuedRefreshToken issuedRefreshToken = refreshTokenService.create(user.getId());

        log.info("Authentification réussie: profileId={}, role={}", user.getId(), user.getRole());

        return buildTokenResponse(user, accessToken, issuedRefreshToken);
    }

    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {

        RefreshTokenService.IssuedRefreshToken newRefreshToken =
            refreshTokenService.rotate(rawRefreshToken);

        ProfileUserDetails user =
            userDetailsService.loadUserById(newRefreshToken.profileId());

        String newAccessToken = jwtService.generateToken(user);

        return buildTokenResponse(user, newAccessToken, newRefreshToken);
    }

    public void logout(String rawRefreshToken) {

        refreshTokenService.revoke(rawRefreshToken);
    }

    private LoginResponse buildTokenResponse(ProfileUserDetails user, String accessToken, RefreshTokenService.IssuedRefreshToken refreshToken) {

        return new LoginResponse(accessToken, "Bearer", jwtService.getExpirationInSeconds(), refreshToken.token(), refreshToken.expiresIn(), user.getId(), user.getEmail(), user.getRole());
    }
}