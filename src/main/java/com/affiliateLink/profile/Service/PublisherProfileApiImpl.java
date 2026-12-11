package com.affiliateLink.profile.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.affiliateLink.profile.Entity.ProfileStatus;
import com.affiliateLink.profile.PublisherProfileApi;
import com.affiliateLink.profile.Repository.PublisherRepository;

@Service
@Transactional(readOnly = true)
public class PublisherProfileApiImpl implements PublisherProfileApi {

    private final PublisherRepository publisherRepository;

    public PublisherProfileApiImpl(PublisherRepository publisherRepository) {
        this.publisherRepository = publisherRepository;
    }

    @Override
    public boolean isActivePublisher(Long publisherId) {
        return publisherRepository.findById(publisherId)
                .filter(publisher -> publisher.getStatus() == ProfileStatus.ACTIVE)
                .isPresent();
    }
}
