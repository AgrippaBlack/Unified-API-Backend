package com.example.UnifiedAPI.service.adapter;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.entity.SyncRunRecord;
import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.util.EntityType;
import com.example.UnifiedAPI.util.FetchStatus;
import com.example.UnifiedAPI.util.SyncRecordStage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.example.UnifiedAPI.util.EntityType.*;

@Component
@RequiredArgsConstructor
public class MockConnectorAdapter implements ConnectorAdapter{

    private static final Logger logger = LoggerFactory.getLogger(MockConnectorAdapter.class);

    private final SyncRunRecordRepository syncRunRecordRepository;
    private final ObjectMapper objectMapper;

    @Override
    public String getAdapterId() {
        return "mock";
    }

    @Override
    public void startFetch(SyncRun syncRun) {

        EntityType entityType = syncRun.getPipeline().getEntityType();
        logger.info("Mock Connector adapter Generating records for Sync Run : {}  and for entity type : {}",syncRun.getId(),entityType);

        String prefix = switch(entityType)
        {
            case ORDERS -> "ORD";
            case RETURNS -> "RET";
            case SETTLEMENTS -> "STL";
            default->"GEN";
        };

        for(int i = 1 ; i<=3 ; i++)
        {
            Map<String,Object> data = new HashMap<>();
            data.put("id",prefix+"-00"+i);
            data.put("amount",1500*i);
            data.put("status",switch(i) {
              case 1 -> "Shipped";
              case 2 -> "Cancelled";
              default -> "In Progress";
            });

            data.put("date","2026-04-01");

            SyncRunRecord record = new SyncRunRecord();
            record.setSyncRun(syncRun);
            record.setStage(SyncRecordStage.RAW);
            record.setRawJson(toJson(data));
            syncRunRecordRepository.save(record);

        }

    }

    @Override
    public FetchStatus checkFetch(SyncRun syncRun) {
        return FetchStatus.DONE;
    }

    @Override
    public void finalizeFetch(SyncRun syncRun) {

    }

    private String toJson(Map<String,Object> data)
    {
        try {
             return objectMapper.writeValueAsString(data);
        }
        catch (JsonProcessingException e)
        {
            throw new RuntimeException("Failed to serialize the JSON from startFetch");
        }
    }

}
