package com.affiliateLink.profile.Service.impl;

import java.util.List;
import java.util.Optional;

import com.affiliateLink.profile.Mapper.PublisherMapper;
import com.affiliateLink.profile.dto.PublisherResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.affiliateLink.profile.Entity.Publisher;
import com.affiliateLink.profile.Repository.ProfileRepository;
import com.affiliateLink.profile.Repository.PublisherRepository;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.Service.PublisherService;
import com.affiliateLink.profile.dto.PublisherRequest;

@Service 
public class PublisherServiceImpl implements PublisherService{
    
    private final ProfileRepository profileRepository;
    private final PublisherRepository publisherRepository;
    private final ProfileService profileService;
    private final PasswordEncoder passwordEncoder;
    private final PublisherMapper publisherMapper;

    public PublisherServiceImpl(ProfileRepository profileRepository , PublisherRepository publisherRepository , ProfileService profileService , PasswordEncoder passwordEncoder, PublisherMapper publisherMapper){
        this.profileRepository = profileRepository;
        this.publisherRepository = publisherRepository;
        this.profileService = profileService;
        this.passwordEncoder = passwordEncoder;
        this.publisherMapper = publisherMapper;
    }

    public PublisherResponse save(PublisherRequest request){
        profileService.validateEmailAvailability(request.email());
        String encodedPassword = passwordEncoder.encode(request.password());
        Publisher publisher = new Publisher(request.email(), encodedPassword, request.firstName(), request.lastName(), request.niche(), request.bio(), request.country());
        return publisherMapper.toResponse(profileRepository.save(publisher));
    }

    public List<PublisherResponse> getPublishers(){
        return publisherMapper.toResponseList(publisherRepository.findAll());
    }

    public Optional<PublisherResponse> getPublisher(Long id){
        return publisherRepository.findById(id).map(publisherMapper::toResponse);
    }

}
