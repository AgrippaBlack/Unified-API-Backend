package com.example.UnifiedAPI.service;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.function.Supplier;

@Service
public class ExternalHttpClient {

   private static final Logger log = LoggerFactory.getLogger(ExternalHttpClient.class);

   private final RestClient restClient;
   private final RetryRegistry retryRegistry;
   private final CircuitBreakerRegistry circuitBreakerRegistry;

    public ExternalHttpClient(RestClient restClient, RetryRegistry retryRegistry, CircuitBreakerRegistry circuitBreakerRegistry) {
        this.restClient = restClient;
        this.retryRegistry = retryRegistry;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    public <T> T get(String callerName , String url , Class<T> responseType , Map<String,String> headers)
    {
      return executeWithResilience(callerName,url,()->restClient.get()
              .uri(url)
              .headers(h->headers.forEach(h::set))
              .retrieve()
              .body(responseType));
    }

    public <T> T post(String callerName , String url , Object body , Class<T> responseType , Map<String,String> headers)
    {
       return executeWithResilience(callerName,url , ()->restClient.post()
                .uri(url)
                .headers(h->headers.forEach(h::set))
                .body(body)
                .retrieve()
                .body(responseType));
    }

    public <T> T postForm(String callerName , String url , MultiValueMap<String,String> formBody , Class<T> responseType)
    {
        return executeWithResilience(callerName , url , ()->
                restClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(formBody)
                        .retrieve()
                        .body(responseType));
    }

    private <T> T executeWithResilience(String callerName , String url , Supplier<T> supplier)
    {
        Retry retry = retryRegistry.retry(callerName);
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(callerName);

        Supplier<T> decorated = CircuitBreaker.decorateSupplier(
                circuitBreaker,
                Retry.decorateSupplier(retry,supplier)
        );

        try {
            return decorated.get();
        } catch (Exception e) {
            log.warn("External Call Failed [ caller = {} , url = {}] : {} ",callerName,url,e.getMessage());
            throw e;
        }
    }


}
