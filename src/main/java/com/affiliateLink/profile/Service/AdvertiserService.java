package com.affiliateLink.profile.Service;

import java.util.List;
import java.util.Optional;

import com.affiliateLink.profile.dto.AdvertiserRequest;
import com.affiliateLink.profile.dto.AdvertiserResponse;

public interface AdvertiserService {

    AdvertiserResponse save(AdvertiserRequest request);

    List<AdvertiserResponse> getAdvertisers();

    Optional<AdvertiserResponse> getAdvertiser(Long id);
}
