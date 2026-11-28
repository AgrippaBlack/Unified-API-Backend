package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.repository.PipelineRepository;
import com.example.UnifiedAPI.util.PipelineStatus;
import com.example.UnifiedAPI.util.SyncMode;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CronTriggerJob {

   private static final Logger log = LoggerFactory.getLogger(CronTriggerJob.class);

   private final PipelineRepository pipelineRepository;
   private final SyncEngineService syncEngineService;

   @Lazy
   @Autowired
   private CronTriggerJob cronTriggerJob;

   @Scheduled(cron = "0 * * * * *")
    public void evaluateCronPipelines()
   {
       List<Pipeline> pipelines = pipelineRepository.findBySyncModeAndStatusAndCronExpressionsIsNotNull(SyncMode.CRON, PipelineStatus.ACTIVE);

       if(pipelines.isEmpty())
       {
           return ;
       }

       LocalDateTime now = LocalDateTime.now();

       log.debug("Evaluating {} cron Pipelines at : {}",pipelines.size(),LocalDateTime.now());
       for(Pipeline pipeline : pipelines)
       {
           try {
               cronTriggerJob.evaluateOnePipeline(pipeline,LocalDateTime.now());
           }
           catch (Exception e)
           {
               log.error("Cron Evaluation Failed for pipeline : {} at {} with error Message : {}",pipeline.getId(),LocalDateTime.now(),e.getMessage());
           }
       }

   }

   @Transactional
    public void evaluateOnePipeline(Pipeline pipeline , LocalDateTime now)
   {
       CronExpression cron;
       try {
           cron = CronExpression.parse(pipeline.getCronExpressions());
       }
       catch(IllegalArgumentException e)
       {
           log.warn("Invalid cron Expressions for Pipeline : {} , {}",pipeline.getId(),pipeline.getCronExpressions());
           return ;
       }

       LocalDateTime reference = pipeline.getLastSyncedAt()!=null?pipeline.getLastSyncedAt():pipeline.getCreatedAt();

       LocalDateTime nextFire = cron.next(reference);

       if(nextFire==null||nextFire.isAfter(now))
       {
           return;
       }

       try {
           syncEngineService.triggerPipelineForTenant(pipeline.getId(),pipeline.getTenant().getId());
           pipeline.setLastSyncedAt(LocalDateTime.now());
           pipelineRepository.save(pipeline);
       }
       catch(InvalidOperationException e)
       {
           log.info("Skipping cron fire for Pipeline {} : because of error : {}",pipeline.getId(),e.getMessage());
       }

   }


}
