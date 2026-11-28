package com.example.UnifiedAPI.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.UnifiedAPI.dto.*;
import com.example.UnifiedAPI.entity.RefreshToken;
import com.example.UnifiedAPI.entity.SessionResponse;
import com.example.UnifiedAPI.util.AuthContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.UnifiedAPI.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final AuthContext authContext;
	
	public AuthController(AuthService authService , AuthContext authContext) {
		super();
		this.authService = authService;
		this.authContext = authContext;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request , HttpServletRequest httpRequest)
	{
		return ResponseEntity.ok(authService.register(request , httpRequest));
	}
	
	@PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest  request, HttpServletRequest httpRequest)
    {
		return ResponseEntity.ok(authService.login(request , httpRequest));
    }

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request , HttpServletRequest httpRequest)
	{
		return ResponseEntity.ok(authService.refresh(request.getRefreshTokenPlainText() , httpRequest));
	}

	@PostMapping("/logout")
	public ResponseEntity<Map<String,String>> logout(@Valid @RequestBody RefreshTokenRequest request)
	{
		authService.logout(request.getRefreshTokenPlainText());
		return ResponseEntity.ok(Map.of("message" ,"Logged out succesfully"));
	}

	@GetMapping("/sessions")
	public ResponseEntity<List<SessionResponse>> listSessions()
	{
		Long userId = authContext.getUserId();

		List<RefreshToken> sessions = authService.listSessions(userId);

		List<SessionResponse> response = sessions.stream()
				.map(s->new SessionResponse(s.getFamilyId(),
						s.getBrowserName(),
						s.getOsName(),
						s.getDeviceType(),
						s.getIpAddress(),
						s.getCreatedAt(),
						s.getLastUsedAt(),
						false
				))
				.collect(Collectors.toList());

		return ResponseEntity.ok(response);

	}

	@DeleteMapping("/sessions/{familyId}")
	public ResponseEntity<Map<String,String>> revokeSession(@PathVariable String familyId)
	{
		Long userId = authContext.getUserId();
		authService.revokeSession(userId,familyId);
		return ResponseEntity.ok(Map.of("message","Family Revoked Successfully"));
	}

	@PostMapping("/logout-all")
	public ResponseEntity<Map<String,String>> logoutAll()
	{
		Long userId = authContext.getUserId();
		authService.logoutAll(userId);
		return ResponseEntity.ok(Map.of("message","Logout out from all Decices Succesfull"));
	}

	@GetMapping("/me")
	public ResponseEntity<?> me(HttpServletRequest request)
	{
		return ResponseEntity.ok(Map.of(
				"userId" , request.getAttribute("userId"),
				"tenantId" , request.getAttribute("tenantId"),
				"email" , request.getAttribute("email"),
				"role" , request.getAttribute("role")
				));
    }

	@PostMapping("/mfa/verify")
	public ResponseEntity<AuthResponse> verifyMfaLogin(@Valid @RequestBody MfaLoginRequest request , HttpServletRequest httprRequest)
	{
         return ResponseEntity.ok(authService.verifyMfaLogin(request,httprRequest));
	}
}
