package com.affiliateLink.profile.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class Admin extends Profile {

    protected Admin() {
    }

    public Admin(String email, String encodedPassword) {
        super(email, encodedPassword, ProfileRole.ADMIN);
        activate();
    }
}
