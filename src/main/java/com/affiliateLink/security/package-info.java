@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {
                "profile::service",
                "profile::dto",
                "exception"
        }
)
package com.affiliateLink.security;