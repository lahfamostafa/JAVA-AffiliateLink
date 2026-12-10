package com.affiliateLink.profile.Service.impl;

import java.util.List;
import java.util.Optional;

import com.affiliateLink.profile.Mapper.AdvertiserMapper;
import com.affiliateLink.profile.dto.AdvertiserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.affiliateLink.profile.Entity.Advertiser;
import com.affiliateLink.profile.Repository.AdvertiserRepository;
import com.affiliateLink.profile.Repository.ProfileRepository;
import com.affiliateLink.profile.Service.AdvertiserService;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.dto.AdvertiserRequest;

@Service 
public class AdvertiserServiceImpl implements AdvertiserService{

    private final AdvertiserRepository advertiserRepository;
    private final ProfileRepository profileRepository;
    private final ProfileService profileService;
    private final PasswordEncoder passwordEncoder;
    private final AdvertiserMapper advertiserMapper;


    public AdvertiserServiceImpl(AdvertiserRepository advertiserRepository , ProfileRepository profileRepository , ProfileService profileService , PasswordEncoder passwordEncoder, AdvertiserMapper advertiserMapper){
        this.advertiserRepository = advertiserRepository;
        this.profileRepository = profileRepository;
        this.profileService = profileService;
        this.passwordEncoder = passwordEncoder;
        this.advertiserMapper = advertiserMapper;
    }

    public AdvertiserResponse save(AdvertiserRequest request){
        profileService.validateEmailAvailability(request.email());
        String encodedPassword = passwordEncoder.encode(request.password());
        Advertiser advertiser = new Advertiser(request.email(), encodedPassword, request.companyName(), request.sector(), request.website());
        return advertiserMapper.toResponse(profileRepository.save(advertiser));
    }

    public List<AdvertiserResponse> getAdvertisers(){
        return advertiserMapper.toResponseList(advertiserRepository.findAll());
    }

    public Optional<AdvertiserResponse> getAdvertiser(Long id){
        return advertiserRepository.findById(id).map(advertiserMapper::toResponse);
    }

}
