package com.example.UnifiedAPI.exception;

public class InvalidOAuthStateException extends RuntimeException{

    public InvalidOAuthStateException()
    {
        super("Invalid or Expired State Param ."+"Possible CSRF Attack Detected");
    }


}
