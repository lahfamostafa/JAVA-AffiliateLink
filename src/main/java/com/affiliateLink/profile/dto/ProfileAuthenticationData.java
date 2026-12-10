package com.affiliateLink.profile.dto;

import com.affiliateLink.profile.Entity.ProfileRole;
import com.affiliateLink.profile.Entity.ProfileStatus;

public record ProfileAuthenticationData(
        Long id,
        String email,
        String password,
        ProfileRole role,
        ProfileStatus status
) {
}