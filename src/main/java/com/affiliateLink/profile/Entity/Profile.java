package com.affiliateLink.profile.Entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "profiles")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileStatus status = ProfileStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private ProfileRole role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Profile() {
    }

    protected Profile(String email, String encodedPassword, ProfileRole role) {
        this.email = email;
        this.password = encodedPassword;
        this.role = role;
        this.status = ProfileStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public ProfileStatus getStatus() {
        return status;
    }

    public ProfileRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void activate() {
        this.status = ProfileStatus.ACTIVE;
    }

    public void suspend() {
        this.status = ProfileStatus.SUSPENDED;
    }

    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }
}
