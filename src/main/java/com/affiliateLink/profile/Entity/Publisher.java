
package com.affiliateLink.profile.Entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter 
@Table(name = "publishers")
public class Publisher extends Profile {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String niche;

    @Column(length = 2000)
    private String bio;

    private String country;

    protected Publisher(){}

    public Publisher(String email, String encodedPassword, String firstName, String lastName, String niche, String bio, String country) {
        super(email, encodedPassword, ProfileRole.PUBLISHER);
        this.firstName = firstName;
        this.lastName = lastName;
        this.niche = niche;
        this.bio = bio;
        this.country = country;
    }

}
