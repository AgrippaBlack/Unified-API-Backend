package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findByFamilyId(String familyId);
    List<RefreshToken> findByUser_Id(Long userId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true , r.revokedAt = :now , r.revokedReason = :reason WHERE r.familyId = :familyId AND r.revoked = false")
    int revokeFamily(@Param("familyId") String familyId , @Param("now") LocalDateTime now , @Param("reason") String reason);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true , r.revokedAt = :now , r.revokedReason = :reason WHERE r.user.id = :userId AND r.revoked = false")
    int revokeAllForUser(@Param("userId") Long userId , @Param("now") LocalDateTime now , @Param("reason") String reason);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt< :now")
    int deleteExpiredTokens(@Param("now") LocalDateTime now);

    @Query("SELECT r FROM RefreshToken r WHERE r.user.id = :userId " +
            "AND r.revoked = false AND r.expiresAt > :now " +
            "AND r.createdAt = (SELECT MAX(r2.createdAt) FROM RefreshToken r2 WHERE r2.familyId = r.familyId)")
    List<RefreshToken> findActiveSessionForUser(@Param("userId") Long userId,@Param("now") LocalDateTime now);





}
