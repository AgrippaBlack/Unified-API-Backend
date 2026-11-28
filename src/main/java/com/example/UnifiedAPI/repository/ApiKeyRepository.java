package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey,Long> {

    Optional<ApiKey> findByKeyHash(String keyHash);
    List<ApiKey> findByUser_IdAndRevokedFalse(Long userId);
    Optional<ApiKey> findByIdAndUser_Id(Long id , Long userId);
    @Modifying
    @Query("UPDATE ApiKey k SET k.lastUsedAt = :now WHERE k.id=:id")
    int updateLastUsedAt(@Param("id") Long id , @Param("now")LocalDateTime now);

}
