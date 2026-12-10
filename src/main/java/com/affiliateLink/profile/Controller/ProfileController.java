package com.affiliateLink.profile.Controller;

import com.affiliateLink.profile.dto.AdvertiserResponse;
import com.affiliateLink.profile.dto.PublisherResponse;
import org.springframework.web.bind.annotation.*;

import com.affiliateLink.profile.Service.AdvertiserService;
import com.affiliateLink.profile.Service.ProfileService;
import com.affiliateLink.profile.Service.PublisherService;
import java.util.*;
import org.springframework.http.*;

@RestController 
@RequestMapping("/api")
public class ProfileController {
    private final PublisherService publisherService;
    private final AdvertiserService advertiserService;
    private final ProfileService profileService;

    public ProfileController(PublisherService publisherService , AdvertiserService advertiserService , ProfileService profileService){
        this.publisherService = publisherService;
        this.advertiserService = advertiserService;
        this.profileService = profileService;
    }
    
    @GetMapping("/publishers")
    public List<PublisherResponse> getPublishers() {
        return publisherService.getPublishers();
    }

    @GetMapping("/advertisers")
    public List<AdvertiserResponse> getAdvertisers() {
        return advertiserService.getAdvertisers();
    }

    @GetMapping("/advertisers/{id}")
    public ResponseEntity<?> getAdvertiser(@PathVariable Long id) {
        Optional<AdvertiserResponse> advertiser = advertiserService.getAdvertiser(id);
        if (advertiser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(advertiser.get());
    }
    
    @GetMapping("/publishers/{id}")
    public ResponseEntity<?> getPublisher(@PathVariable Long id) {
        Optional<PublisherResponse> publisher = publisherService.getPublisher(id);
        if (publisher.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(publisher.get());
    }
    
    @PatchMapping("/admin/profiles/{id}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable Long id){
        profileService.changeStatus(id);
        return ResponseEntity.noContent().build();
    }
    
}
