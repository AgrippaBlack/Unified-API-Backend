package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.MfaLoginRequest;
import com.example.UnifiedAPI.entity.RefreshToken;
import com.example.UnifiedAPI.exception.DuplicateResourceException;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.UnifiedAPI.dto.AuthResponse;
import com.example.UnifiedAPI.dto.LoginRequest;
import com.example.UnifiedAPI.dto.RegisterRequest;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.repository.TenantRepository;
import com.example.UnifiedAPI.repository.UserRepository;
import com.example.UnifiedAPI.util.JwtUtil;


import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

	private final TenantRepository tenantRepository;
	private final UserRepository userRepository ;
	private final JwtUtil jwt;
	private final RefreshTokenService refreshTokenService;
	@Autowired
	private PasswordEncoder passwordEncoder;
	private final TotpService totpService;
	public AuthService(TenantRepository tenantRepository, UserRepository userRepository, JwtUtil jwt , RefreshTokenService refreshTokenService , TotpService totpService) {
		super();
		this.tenantRepository = tenantRepository;
		this.userRepository = userRepository;
		this.jwt = jwt;
		this.refreshTokenService = refreshTokenService;
		this.totpService = totpService;
	}
	
	@Transactional
	public AuthResponse register(RegisterRequest request , HttpServletRequest httpRequest)
	{
		if(userRepository.findByEmail(request.getEmail()).isPresent())
		{
			throw new DuplicateResourceException("Email already Registered");
		}
		
		String slug = generateSlug(request.getCompanyName());
		Tenant tenant = new Tenant();
		tenant.setName(request.getCompanyName());
		tenant.setPlan("Free");
		tenant.setSlug(slug);
		tenantRepository.save(tenant);
		
		User user = new User();
		user.setTenant(tenant);
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole("ADMIN");
		userRepository.save(user);
		
		String token = jwt.generateToken(user.getId(), tenant.getId(), user.getEmail(), user.getRole());
		String refreshToken = refreshTokenService.issueNewFamily(user,tenant,httpRequest);
		
		return new AuthResponse(token , user.getEmail() , user.getRole(),tenant.getName(),refreshToken);
	}
	
	public AuthResponse login(LoginRequest request , HttpServletRequest httpRequest)
	{
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(()->new InvalidOperationException("Invalid Email or Password"));
		
		if(!passwordEncoder.matches(request.getPassword(),user.getPassword()))
		{
			throw new InvalidOperationException("Invalid Password");
		}

		if(totpService.isEnabled(user.getId()))
		{
			String challengeToken = jwt.generateChallengeToken(user.getId());
			return new AuthResponse(true,challengeToken);
		}
		
		String token = jwt.generateToken(user.getId(),user.getTenant().getId(),user.getEmail(),user.getRole());
		String refreshToken = refreshTokenService.issueNewFamily(user,user.getTenant() , httpRequest);
		
		return new AuthResponse(token , user.getEmail() , user.getRole() , user.getTenant().getName() , refreshToken);
	}

	public AuthResponse refresh(String refreshTokenPlainText , HttpServletRequest request)
	{
		RefreshTokenService.RotationResult result = refreshTokenService.rotate(refreshTokenPlainText , request);

		User user = result.getUser();
		Tenant tenant = result.getTenant();

		String accessToken = jwt.generateToken(user.getId(),tenant.getId(),user.getEmail(),user.getRole());

		return new AuthResponse(accessToken,user.getEmail(),user.getRole(),tenant.getName(),result.getNewPlaintext());
	}

	public void logout(String refreshTokenPlainText)
	{
		refreshTokenService.revokeByToken(refreshTokenPlainText,"USER_LOGOUT");
	}

	public List<RefreshToken> listSessions(Long userId) {
		return refreshTokenService.listActiveSessions(userId);
	}

	public void revokeSession(Long userId, String familyId) {
		refreshTokenService.revokeSession(userId, familyId);
	}

	public void logoutAll(Long userId) {
		refreshTokenService.revokeAllForUser(userId);
	}

    public AuthResponse verifyMfaLogin(MfaLoginRequest request , HttpServletRequest httpRequest)
	{
		if(!jwt.isChallengeTokenValid(request.getChallengeToken()))
		{
			throw new InvalidOperationException("Invalid or Expired Challenge Code");
		}

		Long userId = jwt.extractChallengeUserId(request.getChallengeToken());
		User user = userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("No Such user found with this Challenge token"));

		boolean verified ;

		if(request.getCode()!=null && !request.getCode().isBlank())
		{
			verified = totpService.verifyCode(user , request.getCode());
		}else if(request.getRecoveryCode()!=null && !request.getRecoveryCode().isBlank())
		{
			verified = totpService.verifyRecoveryCode(user,request.getRecoveryCode());
		}
		else {
			throw new InvalidOperationException("Either Code or Recovery Code must be provided");
		}

		if(!verified)
		{
			throw new InvalidOperationException("Invalid Recovery code or Verification Code");
		}

		String accessToken = jwt.generateToken(user.getId(),user.getTenant().getId(),user.getEmail(), user.getRole());
		String refreshToken = refreshTokenService.issueNewFamily(user , user.getTenant() , httpRequest);
		return new AuthResponse(accessToken , user.getEmail() , user.getRole(),user.getTenant().getName() , refreshToken);
	}
	
	private String generateSlug(String companyName)
	{
		String slug = companyName.toLowerCase()
		.replaceAll("[^a-z0-9\\s]", "")
		.replaceAll("\\s+", "-");
		String finalSlug = slug;
		int counter = 1;
		while(tenantRepository.existsBySlug(finalSlug))
		{
			finalSlug = (slug+"-"+counter++);
		}
		return finalSlug;
	}
	
	
	
	
}
