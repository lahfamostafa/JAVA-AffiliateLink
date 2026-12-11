
package com.affiliateLink.profile.Service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.affiliateLink.profile.Entity.Admin;
import com.affiliateLink.profile.Repository.ProfileRepository;
import com.affiliateLink.profile.Service.AdminService;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.dto.AdminRequest;
import com.affiliateLink.profile.dto.AdminResponse;

@Service
public class AdminServiceImpl implements AdminService {

    private final ProfileRepository profileRepository;
    private final ProfileService profileService;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(
            ProfileRepository profileRepository,
            ProfileService profileService,
            PasswordEncoder passwordEncoder) {
        this.profileRepository = profileRepository;
        this.profileService = profileService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public AdminResponse save(AdminRequest request) {

        profileService.validateEmailAvailability(request.email());

        String encodedPassword =
                passwordEncoder.encode(request.password());

        Admin admin = new Admin(request.email(), encodedPassword);

        Admin savedAdmin = profileRepository.save(admin);

        return new AdminResponse(
                savedAdmin.getId(),
                savedAdmin.getEmail(),
                savedAdmin.getRole(),
                savedAdmin.getStatus()
        );
    }
}
