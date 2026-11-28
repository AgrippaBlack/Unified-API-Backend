package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.OAuthState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OAuthStateRepository extends JpaRepository<OAuthState,String> {

    Optional<OAuthState> findByState(String state);

    @Modifying
    @Query("DELETE FROM OAuthState s WHERE s.expiresAt<:now")
    int deletedExpiredRows(@Param("now")LocalDateTime now);
    

}
