
package com.affiliateLink.profile.Mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.affiliateLink.profile.Entity.Publisher;
import com.affiliateLink.profile.dto.PublisherResponse;

@Mapper(componentModel = "spring")
public interface PublisherMapper {

    PublisherResponse toResponse(Publisher publisher);

    List<PublisherResponse> toResponseList(List<Publisher> publishers);
}
