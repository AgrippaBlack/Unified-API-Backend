package com.example.UnifiedAPI.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.UnifiedAPI.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{
	
	private final JwtUtil jwtUtil;

	public JwtAuthFilter(JwtUtil jwtUtil) {
		super();
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		String authHeader = request.getHeader("Authorization");

		if (authHeader == null || !authHeader.startsWith("Bearer ") || authHeader.startsWith("Bearer uap_")) {
			filterChain.doFilter(request, response);
			return;
		}
		
		String token = authHeader.substring(7);
		
		if(!jwtUtil.isTokenValid(token))
		{
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.getWriter().write("{\"message\":\"Invalid or expired token\",\"status\":401}");
			return ;
		}
		
		Long userId = jwtUtil.extractUserId(token);
		String email = jwtUtil.extractEmail(token);
		Long tenantId = jwtUtil.extractTenantId(token);
		String role = jwtUtil.extractRole(token);
		
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, null,List.of(new SimpleGrantedAuthority("ROLE_"+role)));
		
		request.setAttribute("userId",userId );
		request.setAttribute("email",email );
		request.setAttribute("tenantId",tenantId );
		request.setAttribute("role",role );
		
		SecurityContextHolder.getContext().setAuthentication(authentication);
		
		
		filterChain.doFilter(request, response);
		
      }

	
	

}
