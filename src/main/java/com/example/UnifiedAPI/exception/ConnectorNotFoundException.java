package com.example.UnifiedAPI.exception;

public class ConnectorNotFoundException extends RuntimeException{

    public ConnectorNotFoundException(String connectorSlug)
    {
        super("Connector not found : "+connectorSlug);
    }


}
