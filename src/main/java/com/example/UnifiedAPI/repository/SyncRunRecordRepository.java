package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.SyncRunRecord;
import com.example.UnifiedAPI.util.SyncRecordStage;
import com.example.UnifiedAPI.util.SyncRunStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface SyncRunRecordRepository extends JpaRepository<SyncRunRecord,Long> {

    List<SyncRunRecord> findBySyncRunIdAndStage(Long syncRunId , SyncRecordStage stage);

    long countBySyncRunIdAndStage(Long syncRunId , SyncRecordStage stage);

    @Modifying
    @Transactional
    @Query("DELETE FROM SyncRunRecord r "+"WHERE r.syncRun.id IN ("+
    "SELECT sr.id FROM SyncRun sr "+
    " WHERE sr.completedAt < :cutoff "+
    " AND sr.status IN :terminalStatuses"+
    ")" )
    int deleteOldRecords(
            @Param("cutoff")LocalDateTime cutoff,
            @Param("terminalStatuses") Collection<SyncRunStatus> terminalStatuses
            );

    Page<SyncRunRecord> findBySyncRunId(Long syncRunId , Pageable pageable);

    Page<SyncRunRecord> findBySyncRunIdAndStage(Long syncRunId , SyncRecordStage stage , Pageable pageable);

}
