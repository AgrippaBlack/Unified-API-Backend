package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.PipelineSchema;
import com.example.UnifiedAPI.util.SchemaSide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PipelineSchemaRepository extends JpaRepository<PipelineSchema,Long> {

    Optional<PipelineSchema> findByPipelineIdAndSide(Long pipelineId , SchemaSide side);

    List<PipelineSchema> findByPipelineId(Long pipelineId);

}
