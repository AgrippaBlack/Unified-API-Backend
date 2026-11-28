package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.TotpSecret;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TotpSecretRepository extends JpaRepository<TotpSecret,Long> {

    Optional<TotpSecret> findByUser_Id(Long userId);

}
