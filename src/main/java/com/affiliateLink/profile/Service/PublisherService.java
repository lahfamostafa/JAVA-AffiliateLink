package com.affiliateLink.profile.Service;

import java.util.List;
import java.util.Optional;

import com.affiliateLink.profile.dto.PublisherRequest;
import com.affiliateLink.profile.dto.PublisherResponse;

public interface PublisherService {
    
    PublisherResponse save(PublisherRequest request);

    List<PublisherResponse> getPublishers();

    Optional<PublisherResponse> getPublisher(Long id);
}
