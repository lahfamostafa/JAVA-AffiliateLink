package com.affiliateLink.profile.Service;

import java.util.Optional;

import com.affiliateLink.profile.dto.ProfileAuthenticationData;

public interface ProfileService {
    
    void changeStatus(Long id);

    void validateEmailAvailability(String email);

    Optional<ProfileAuthenticationData> findAuthenticationDataByEmail(String email);

    ProfileAuthenticationData findAuthenticationDataById(Long id);
}
