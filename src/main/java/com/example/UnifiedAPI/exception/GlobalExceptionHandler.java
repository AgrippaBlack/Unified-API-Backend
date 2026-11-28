package com.example.UnifiedAPI.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    //404 Not Found

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleResourceNotFound(ResourceNotFoundException e)
    {
        return buildResponse(HttpStatus.NOT_FOUND,e.getMessage());
    }

    @ExceptionHandler(ConnectorNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleConnectorNotFound(ConnectorNotFoundException e)
    {
        return buildResponse(HttpStatus.NOT_FOUND,e.getMessage());
    }

    @ExceptionHandler(TenantNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleTenantNotfound(TenantNotFoundException e)
    {
        return buildResponse(HttpStatus.NOT_FOUND,e.getMessage());
    }

    //409 Conflict

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String,Object>> handleDuplicateResourceException(DuplicateResourceException e)
    {
        return buildResponse(HttpStatus.CONFLICT , e.getMessage());
    }

    //400 Bad Request

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidOperationException(InvalidOperationException e)
    {
        return buildResponse(HttpStatus.BAD_REQUEST,e.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String,Object>> handleValidationException(ValidationException e)
    {
        return buildResponse(HttpStatus.BAD_REQUEST,e.getMessage());
    }

    @ExceptionHandler(InvalidOAuthStateException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidOAuth(InvalidOAuthStateException e)
    {
        return buildResponse(HttpStatus.BAD_REQUEST,e.getMessage());
    }

   //Validation Error

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handleInvalidMethodArgument(MethodArgumentNotValidException e)
    {
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(exception->exception.getField()+" : "+exception.getDefaultMessage())
                .findFirst()
                .orElse("Validation Failed");

        return buildResponse(HttpStatus.BAD_REQUEST , message);
    }

    //Generic Runtime Exception

        /*@ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGenericException(Exception e)
        {
            return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,"Something went wrong . Please try again");
        }*/

        //Generic RuntimeException - 500

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String,Object>> handleRuntimeException(RuntimeException e)
    {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR , e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> catchAllExceptions(Exception e)
    {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
    }


    //DataBase error

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,Object>> handleDataIntegrityViolations(DataIntegrityViolationException e)
    {
        return buildResponse(HttpStatus.CONFLICT,"A record with this Data already exists or this is reaking some viloations");
    }

    //Response Builder

    private ResponseEntity<Map<String,Object>> buildResponse(HttpStatus status , String message)
    {
        Map<String,Object> map = new HashMap<>();

        map.put("status",status.value());
        map.put("message",message);
        map.put("timestamp", LocalDateTime.now().toString());
        return new ResponseEntity<>(map,status);
    }


}
