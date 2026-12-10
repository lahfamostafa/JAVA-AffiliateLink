package com.affiliateLink.profile.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.affiliateLink.profile.Entity.Profile;
import com.affiliateLink.profile.dto.ProfileAuthenticationData;;
public interface ProfileRepository extends JpaRepository<Profile,Long>{
    Optional<Profile> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query("""
        SELECT new com.affiliateLink.profile.dto.ProfileAuthenticationData(
            p.id,
            p.email,
            p.password,
            p.role,
            p.status
        )
        FROM Profile p
        WHERE p.id = :id
    """)
    Optional<ProfileAuthenticationData> findAuthenticationDataById(
        @Param("id") Long id
    );
}
