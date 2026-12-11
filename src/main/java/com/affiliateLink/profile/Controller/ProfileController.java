package com.affiliateLink.profile.Controller;

import com.affiliateLink.profile.dto.AdminRequest;
import com.affiliateLink.profile.dto.AdminResponse;
import com.affiliateLink.profile.dto.AdvertiserResponse;
import com.affiliateLink.profile.dto.PublisherResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.affiliateLink.profile.Service.AdminService;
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
    private final AdminService adminService;

    public ProfileController(PublisherService publisherService , AdvertiserService advertiserService , ProfileService profileService , AdminService adminService){
        this.publisherService = publisherService;
        this.advertiserService = advertiserService;
        this.profileService = profileService;
        this.adminService = adminService;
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

    
    @PostMapping("/admins")
    public ResponseEntity<AdminResponse> createAdmin(
            @Valid @RequestBody AdminRequest request) {

        AdminResponse admin = adminService.save(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(admin);
    }

    
}
