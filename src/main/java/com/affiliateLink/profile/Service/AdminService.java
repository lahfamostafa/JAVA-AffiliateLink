
package com.affiliateLink.profile.Service;

import com.affiliateLink.profile.dto.AdminRequest;
import com.affiliateLink.profile.dto.AdminResponse;

public interface AdminService {
    AdminResponse save(AdminRequest request);
}
