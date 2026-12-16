package com.affiliateLink.offer.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.affiliateLink.offer.Service.OfferService;
import com.affiliateLink.offer.dto.OfferRequest;
import com.affiliateLink.offer.dto.OfferResponse;
import com.affiliateLink.security.AuthenticatedProfile;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/offres") 
public class OfferContoller {

    private final OfferService offerService;

    public OfferContoller(OfferService offerService){
        this.offerService = offerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferResponse createOffer(@AuthenticationPrincipal AuthenticatedProfile principal,@Valid @RequestBody OfferRequest request){
        return offerService.save(principal.getId(), request);
    }

    @GetMapping("/{id}")
    public OfferResponse getOffer(@PathVariable("id") Long offerId) {
        return offerService.findOfferId(offerId);
    }
    
    @PutMapping("/{id}")
    public OfferResponse modifieOffer(@AuthenticationPrincipal AuthenticatedProfile principal, @PathVariable Long id, @Valid @RequestBody OfferRequest request) {        
        return offerService.updateOffer(id, request, principal.getId());
    }
    
    @DeleteMapping("/{id}")
    public void deleteOffer(@PathVariable Long id) {        
        offerService.deleteOffer(id);
    }
     
}
