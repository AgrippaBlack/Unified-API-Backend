package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.util.SyncRunStatus;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CleanupJob {

    private static final Logger log = LoggerFactory.getLogger(CleanupJob.class);

    private final SyncRunRecordRepository syncRunRecordRepository;

    @Value("${cleanup.records.retention-days:30}")
    private int retentionDays ;

    @Scheduled(cron = "0 0 3 * * *")
    public void cleanupOldRecords()
    {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);

        Set<SyncRunStatus> terminalStatuses = Set.of(
                SyncRunStatus.FAILED,
                SyncRunStatus.COMPLETED,
                SyncRunStatus.PARTIAL
        );

        log.info("Starting Cleanup : deleting sync_runs_records older than {} (retention : {} days)",cutoff,retentionDays);

        try {
            int deleted = syncRunRecordRepository.deleteOldRecords(cutoff,terminalStatuses);
            log.info("Cleanup complete : {} sync_runs_records deleted",deleted);
        } catch (Exception e) {
            log.error("Cleanup Failed at {} because : {}",LocalDateTime.now(),e.getMessage());
        }
    }

}
