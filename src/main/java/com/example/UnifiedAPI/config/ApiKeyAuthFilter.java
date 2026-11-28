package com.example.UnifiedAPI.config;

import com.example.UnifiedAPI.entity.ApiKey;
import com.example.UnifiedAPI.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String KEY_PREFIX = "uap_";

    private final ApiKeyService apiKeyService;

    public ApiKeyAuthFilter(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer " + KEY_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String plainText = authHeader.substring(7);

        ApiKey key = apiKeyService.validateKey(plainText);

        if (key == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"Invalid or revoked API key\",\"status\":401}");
            return;
        }

        request.setAttribute("userId", key.getUser().getId());
        request.setAttribute("email", key.getUser().getEmail());
        request.setAttribute("tenantId", key.getTenant().getId());
        request.setAttribute("role", key.getUser().getRole());

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                key.getUser().getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + key.getUser().getRole()))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
