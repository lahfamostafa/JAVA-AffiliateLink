
package com.affiliateLink.profile.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "advertisers")
public class Advertiser extends Profile {

    @Column(nullable = false)
    private String companyName;

    private String sector;

    private String website;

    protected Advertiser() {
    }

    public Advertiser(
            String email,
            String encodedPassword,
            String companyName,
            String sector,
            String website) {

        super(email, encodedPassword, ProfileRole.ADVERTISER);
        this.companyName = companyName;
        this.sector = sector;
        this.website = website;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getSector() {
        return sector;
    }

    public String getWebsite() {
        return website;
    }
}
