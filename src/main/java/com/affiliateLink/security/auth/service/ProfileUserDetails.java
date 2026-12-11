package com.affiliateLink.security.auth.service;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.affiliateLink.profile.Entity.ProfileRole;
import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.dto.ProfileAuthenticationData;
import com.affiliateLink.security.AuthenticatedProfile;

public class ProfileUserDetails implements UserDetails, AuthenticatedProfile {

    private final ProfileAuthenticationData profile;

    public ProfileUserDetails(ProfileAuthenticationData profile) {
        this.profile = profile;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_" + profile.role())
        );
    }

    @Override
    public String getPassword() {
        return profile.password();
    }

    @Override
    public String getUsername() {
        return profile.email();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return profile.status() == ProfileStatus.ACTIVE;
    }

    public Long getId() {
        return profile.id();
    }

    public String getEmail() {
        return profile.email();
    }

    public ProfileRole getRole() {
        return profile.role();
    }
}