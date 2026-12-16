package com.affiliateLink.affiliate.Controller;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.affiliateLink.affiliate.Service.ClickTrackingService;
import com.affiliateLink.affiliate.dto.ClickRedirectData;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class RedirectController {

    private final ClickTrackingService clickTrackingService;

    public RedirectController(ClickTrackingService clickTrackingService) {
        this.clickTrackingService = clickTrackingService;
    }

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest request) {

        ClickRedirectData click = clickTrackingService.recordClick(code, request.getRemoteAddr());

        URI destination = UriComponentsBuilder
                .fromUriString(click.landingUrl())
                .queryParam("aff_click_id", click.clickId())
                .build()
                .encode()
                .toUri();

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, destination.toString())
                .build();
    }
}