package com.example.UnifiedAPI.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.UnifiedAPI.entity.Tenant;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long>{
  Optional<Tenant> findBySlug(String slug);
  boolean existsBySlug(String slug);
}
