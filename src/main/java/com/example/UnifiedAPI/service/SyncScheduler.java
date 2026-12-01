package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.repository.SyncRunRepository;
import com.example.UnifiedAPI.service.adapter.ConnectorAdapter;
import com.example.UnifiedAPI.service.adapter.ConnectorAdapterRegistry;
import com.example.UnifiedAPI.util.FetchStatus;
import com.example.UnifiedAPI.util.SyncRecordStage;
import com.example.UnifiedAPI.util.SyncRunStatus;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final SyncRunRepository syncRunRepository;
    private final SyncRunRecordRepository syncRunRecordRepository;
    private final ConnectorAdapterRegistry adapterRegistry;
    private final SyncEngineService syncEngineService;

    @Autowired
    @Lazy
    private SyncScheduler self;

    @Scheduled(fixedDelay = 30_000)
    public void advanceSyncRuns()
    {
        self.advancePending();
        self.advanceFetching();
        self.advanceTransforming();
        self.advanceForwarding();
    }

    public void advancePending() {
        List<SyncRun> runs = syncRunRepository.findByStatus(SyncRunStatus.PENDING);
        if(runs.isEmpty())
        {
            return ;
        }
        for(SyncRun run : runs)
        {
            try {
                withRunCorrelation(run,()->self.advanceOnePending(run.getId()));
            }
            catch(Exception e)
            {
                log.error("Unhandled Error advancing PENDING run : {} : {}",run.getId(),e.getMessage());
            }
        }
    }

    @Transactional
    public void advanceOnePending(Long syncRunId)
    {
        SyncRun run = syncRunRepository.findById(syncRunId).orElse(null);
        if(run==null||run.getStatus()!=SyncRunStatus.PENDING)
        {
            return ;
        }
        if(checkCancellation(run))
        {
            return ;
        }
        try {
            run.setStatus(SyncRunStatus.FETCHING);
            run.setStartedAt(LocalDateTime.now());
            run.setLastCheckedAt(LocalDateTime.now());
            ConnectorAdapter adapter = adapterRegistry.getAdapter(
                    run.getPipeline().getConnection().getConnectorDefinition()
            );
            adapter.startFetch(run);
        } catch (Exception e) {
            fail(run,"Start Fetch Failed for Run :"+run.getId()+" with Message "+e.getMessage(),e);
        }
    }


    private void fail(SyncRun run, String message, Exception e) {

        log.error("SyncRuns {} failed : {}",run.getId(),message,e);
        run.setStatus(SyncRunStatus.FAILED);
        run.setErrorMessage(message);
        run.setCompletedAt(LocalDateTime.now());
        run.setLastCheckedAt(LocalDateTime.now());
        syncRunRepository.save(run);

    }

    private boolean checkCancellation(SyncRun run)
    {
        if(run.isCancellationRequested())
        {
            log.info("Sync Run {} cancellation requested - finalization as FAILED ",run.getId());
            run.setStatus(SyncRunStatus.FAILED);
            run.setErrorMessage("Cancelled By User");
            run.setCompletedAt(LocalDateTime.now());
            run.setLastCheckedAt(LocalDateTime.now());
            syncRunRepository.save(run);
            return true;
        }
        return false;
    }

    public void advanceTransforming() {

        List<SyncRun> runs = syncRunRepository.findByStatus(SyncRunStatus.TRANSFORMING);
        if(runs.isEmpty())
        {
            return ;
        }

        for(SyncRun run : runs)
        {
            try {
                withRunCorrelation(run,()->self.advanceOneTransforming(run.getId()));
            } catch (Exception e) {
                fail(run,"Transform Failed : "+e.getMessage(),e);
            }
        }

    }

    @Transactional
    public void advanceOneTransforming(Long syncRunId)
    {
        SyncRun run = syncRunRepository.findById(syncRunId).orElse(null);
        if(run==null||run.getStatus()!=SyncRunStatus.TRANSFORMING)
        {
            return ;
        }

        if(checkCancellation(run))
        {
            return ;
        }

        try {
            syncEngineService.transformRecords(run);
            run.setStatus(SyncRunStatus.FORWARDING);
            run.setLastCheckedAt(LocalDateTime.now());
        } catch (Exception e) {
            fail(run,"Transforming Failed for run : "+run.getId(),e);
        }
    }

    public void advanceFetching()
    {

        List<SyncRun> runs = syncRunRepository.findByStatus(SyncRunStatus.FETCHING);
        if(runs.isEmpty())
        {
            return ;
        }
        for(SyncRun run : runs)
        {
            try {
                withRunCorrelation(run,()->self.advanceOneFetching(run.getId()));
            } catch (Exception e) {
                fail(run,"Check Fetched failed with Message "+ e.getMessage(),e);
            }

        }

    }

    @Transactional
    public void advanceOneFetching(Long syncRunId)
    {
        SyncRun run = syncRunRepository.findById(syncRunId).orElse(null);
        if(run==null||run.getStatus()!=SyncRunStatus.FETCHING)
        {
            return ;
        }
        if(checkCancellation(run))
        {
            return ;
        }
        try {
            ConnectorAdapter adapter = adapterRegistry.getAdapter(run.getPipeline().getConnection().getConnectorDefinition());
            FetchStatus status = adapter.checkFetch(run);
            run.setLastCheckedAt(LocalDateTime.now());
            switch (status)
            {
                case DONE -> {
                    adapter.finalizeFetch(run);
                    long fetched = syncRunRecordRepository.countBySyncRunIdAndStage(run.getId(),SyncRecordStage.RAW);
                    run.setRecordsFetched((int)fetched);
                    run.setStatus(SyncRunStatus.TRANSFORMING);
                    log.info("SyncRun {} fetched {} records , moving to Transformation" , run.getId(),fetched);
                }
                case FAILED -> fail(run,"Adaper Reported fetch Failure",null);
            }
        } catch (Exception e) {
            fail(run,"Check Fetch Failed : "+e.getMessage(),e);
        }
    }


    public void advanceForwarding()
    {
        List<SyncRun> runs = syncRunRepository.findByStatus(SyncRunStatus.FORWARDING);
        if(runs.isEmpty())
        {
            return ;
        }
        for(SyncRun run : runs) {
            try {
                withRunCorrelation(run,()->self.advanceOneForwarding(run.getId()));
            } catch (Exception e) {
                fail(run,"Advance Forwarding Failed with message :"+e.getMessage(),e);
            }

        }
    }

    @Transactional
    public void advanceOneForwarding(Long syncRunId)
    {
        SyncRun run = syncRunRepository.findById(syncRunId).orElse(null);
       if(run==null||run.getStatus()!=SyncRunStatus.FORWARDING)
       {
           return ;
       }
       if(checkCancellation(run))
       {
           return ;
       }
       try {
           syncEngineService.forwardRecords(run);
           long forwarded = syncRunRecordRepository.countBySyncRunIdAndStage(run.getId(),SyncRecordStage.FORWARDED);
           long failed = syncRunRecordRepository.countBySyncRunIdAndStage(run.getId(),SyncRecordStage.FAILED);
           run.setRecordsDelivered((int)forwarded);
           run.setRecordsFailed((int)failed);
           run.setCompletedAt(LocalDateTime.now());
           run.setLastCheckedAt(LocalDateTime.now());

           if(failed==0)
           {
               run.setStatus(SyncRunStatus.COMPLETED);
           }
           else if(forwarded==0)
           {
               run.setStatus(SyncRunStatus.FAILED);
               run.setErrorMessage("All Records Failed");
           }
           else {
               run.setStatus(SyncRunStatus.PARTIAL);
           }

           // Update the pipeline's last-synced timestamp on any non-FAILED completion
           if (run.getStatus() != SyncRunStatus.FAILED) {
               Pipeline pipeline = run.getPipeline();
               pipeline.setLastSyncedAt(LocalDateTime.now());
               // No explicit save — pipeline is a managed entity, JPA auto-flushes at tx commit
           }

           log.info("Sync Run : {} finished : delivered = {} , status = {} , failed = {} , fetched = {}",
                   run.getId(),run.getRecordsDelivered(),run.getStatus(),run.getRecordsFailed(),run.getRecordsFetched());
       } catch (Exception e) {
           fail(run,"Advance Forwarding Failed : "+e.getMessage(),e);
       }
    }

    private void withRunCorrelation(SyncRun run , Runnable work)
    {
        String previous = MDC.get("correlationId");
        String id = run.getOriginCorrelationId();
        if(( id == null)||(id.isBlank()))
        {
            id = "run-" + run.getId();
        }
        MDC.put("correlationId",id);
        try {
            work.run();
        } finally {
            if(previous != null)
            {
                MDC.put("correlationId" , previous);
            }
            else {
                MDC.remove("correlationId");
            }
        }
    }



}
