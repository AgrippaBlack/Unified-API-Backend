package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.RecoveryCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecoveryCodeRepository extends JpaRepository<RecoveryCode , Long> {

    Optional<RecoveryCode> findByCodeHashAndUser_Id(String codeHash , Long userId);

    List<RecoveryCode> findByUser_IdAndUsedFalse(Long userId);

    @Modifying
    @Query("DELETE FROM RecoveryCode r WHERE r.user.id = :userId")
    int deleteByUserId(@Param("userId") Long userId);

}
