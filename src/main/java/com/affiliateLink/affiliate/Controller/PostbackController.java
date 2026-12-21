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
import com.affiliateLink.affiliate.Service.PostbackRateLimiter;
import com.affiliateLink.affiliate.dto.ConversionSubmissionResult;
import com.affiliateLink.affiliate.dto.PostbackRequest;
import com.affiliateLink.security.AuthenticatedProfile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/postbacks")
public class PostbackController {

    private final ConversionService conversionService;
    private final PostbackRateLimiter postbackRateLimiter;

    public PostbackController(
            ConversionService conversionService,
            PostbackRateLimiter postbackRateLimiter) {
        this.conversionService = conversionService;
        this.postbackRateLimiter = postbackRateLimiter;
    }

    @PostMapping
    public ResponseEntity<Void> submitPostback(@Valid @RequestBody PostbackRequest request, @AuthenticationPrincipal AuthenticatedProfile principal) {
        ConversionSubmissionResult result = conversionService.submit(principal.getId(), request);
        HttpStatus status = result.duplicate() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).build();
    }

    @PostMapping
    public ResponseEntity<?> submitPostback(
            @Valid @RequestBody PostbackRequest request,
            @AuthenticationPrincipal AuthenticatedProfile principal,
            HttpServletRequest servletRequest) {

        PostbackRateLimiter.Decision decision =
                postbackRateLimiter.tryAcquire(principal.getId());

        if (!decision.allowed()) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "La limite de postbacks par minute est dépassée.");
            problem.setTitle("Trop de postbacks");
            problem.setInstance(URI.create(servletRequest.getRequestURI()));

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(
                            HttpHeaders.RETRY_AFTER,
                            Long.toString(decision.retryAfterSeconds()))
                    .body(problem);
        }

        ConversionSubmissionResult result =
                conversionService.submit(principal.getId(), request);

        HttpStatus status = result.duplicate()
                ? HttpStatus.OK
                : HttpStatus.CREATED;

        return ResponseEntity.status(status).build();
    }
}