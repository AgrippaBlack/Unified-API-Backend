package com.example.UnifiedAPI.service.adapter;

import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.exception.InvalidOAuthStateException;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ConnectorAdapterRegistry {

    private final Map<String,ConnectorAdapter> adapters;

    public ConnectorAdapterRegistry(List<ConnectorAdapter> adapterList)
    {
        adapters = adapterList.stream()
                .collect(Collectors.toMap(ConnectorAdapter::getAdapterId, Function.identity()));
    }

    public ConnectorAdapter getAdapter(ConnectorDefinition connector)
    {
        String adapterId = connector.getApiAdapter();

        if(adapterId==null||adapterId.isBlank())
        {
            adapterId = "mock";
        }

        ConnectorAdapter adapter = adapters.get(adapterId);

        if(adapter==null)
        {
            throw new InvalidOperationException("No connector adapter registered of this type :"+adapterId + "contaning this connector :"+connector.getSlug());
        }
        return adapter;
    }

}
