@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {
        "profile::service",
        "profile::dto",
        "exception::api"
    }
)
@org.springframework.modulith.NamedInterface("api")

package com.affiliateLink.security;