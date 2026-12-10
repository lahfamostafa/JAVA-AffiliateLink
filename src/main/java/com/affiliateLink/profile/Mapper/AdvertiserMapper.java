
package com.affiliateLink.profile.Mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.affiliateLink.profile.Entity.Advertiser;
import com.affiliateLink.profile.dto.AdvertiserResponse;

@Mapper(componentModel = "spring")
public interface AdvertiserMapper {

    AdvertiserResponse toResponse(Advertiser advertiser);

    List<AdvertiserResponse> toResponseList(List<Advertiser> advertisers);
}
