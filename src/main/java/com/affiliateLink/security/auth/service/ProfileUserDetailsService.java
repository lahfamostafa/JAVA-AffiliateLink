package com.affiliateLink.security.auth.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.dto.ProfileAuthenticationData;

@Service
public class ProfileUserDetailsService implements UserDetailsService {

    private final ProfileService profileService;
    
    public ProfileUserDetailsService(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        ProfileAuthenticationData profile = profileService
                .findAuthenticationDataByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Identifiants invalides."
                ));

        return new ProfileUserDetails(profile);
    }

    public ProfileUserDetails loadUserById(Long id) {

        ProfileAuthenticationData profile =
            profileService.findAuthenticationDataById(id);

        if (profile == null) {
            throw new UsernameNotFoundException("Utilisateur introuvable.");
        }

        return new ProfileUserDetails(profile);
    }
}