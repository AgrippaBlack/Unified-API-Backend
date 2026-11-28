package com.example.UnifiedAPI.service.adapter;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.util.FetchStatus;

import java.util.List;
import java.util.Map;

public interface ConnectorAdapter {

    String getAdapterId();

    void startFetch(SyncRun syncRun);

    FetchStatus checkFetch(SyncRun syncRun);

    void finalizeFetch(SyncRun syncRun);


}
