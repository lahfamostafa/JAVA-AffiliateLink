package com.affiliateLink.affiliate.Controller;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.affiliateLink.affiliate.Service.ConversionService;
import com.affiliateLink.affiliate.dto.ConversionSubmissionResult;
import com.affiliateLink.affiliate.dto.PostbackRequest;
import com.affiliateLink.security.AuthenticatedProfile;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/postbacks")
public class PostbackController {

    private final ConversionService conversionService;

    public PostbackController(
            ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping
    public ResponseEntity<Void> submitPostback(@Valid @RequestBody PostbackRequest request, @AuthenticationPrincipal AuthenticatedProfile principal) {
        ConversionSubmissionResult result = conversionService.submit(principal.getId(), request);
        HttpStatus status = result.duplicate() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).build();
    }

}