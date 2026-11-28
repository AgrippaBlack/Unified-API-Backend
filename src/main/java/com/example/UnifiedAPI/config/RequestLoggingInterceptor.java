package com.example.UnifiedAPI.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class RequestLoggingInterceptor implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest)request;
        HttpServletResponse httpResponse = (HttpServletResponse)response;

        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();
        String fullPath = queryString!=null?uri+"?"+queryString:uri;

        long startTime = System.currentTimeMillis();

        try {
            chain.doFilter(request,response);
        }
        finally {
            long duration = System.currentTimeMillis()-startTime;
            int status = httpResponse.getStatus();
            if(status>=400)
            {
                log.warn("HTTP - {}-{} -> {}({}ms)",method,fullPath,status,duration);
            }
            else {
                log.info("HTTP- {}-{} -> {}({}ms)",method,fullPath,status,duration);
            }
        }

    }
}
