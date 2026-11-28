package com.example.UnifiedAPI.exception;

public class DuplicateResourceException extends RuntimeException{

    public DuplicateResourceException(String resource , String name)
    {
        super(resource + " already exists with Name "+name);
    }

    public DuplicateResourceException(String message)
    {
        super(message);
    }

}
