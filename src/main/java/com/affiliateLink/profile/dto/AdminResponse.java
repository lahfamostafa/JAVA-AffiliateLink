
package com.affiliateLink.profile.dto;

import com.affiliateLink.profile.Entity.ProfileRole;
import com.affiliateLink.profile.Entity.ProfileStatus;

public record AdminResponse(
    Long id,
    String email,
    ProfileRole role,
    ProfileStatus status
) {
}
