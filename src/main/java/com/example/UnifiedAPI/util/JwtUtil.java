package com.example.UnifiedAPI.util;

import dev.samstevens.totp.secret.SecretGenerator;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;

@Component
public class JwtUtil {

	@Value("${jwt.secret}")
	private String secret;
	
	@Value("${jwt.expiry}")
	private long expiry ;
	
	public String generateToken(Long userId , Long tenantId , String email , String role )
	{
		SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("tenantId",tenantId)
				.claim("email", email)
				.claim("role",role)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis()+expiry))
				.signWith(key)
				.compact();
    }
	
	public Claims extractClaims(String token)
	{
		SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
	
	public Long extractUserId(String token)
	{
		return Long.parseLong(extractClaims(token).getSubject());
	}
	
	public Long extractTenantId(String token)
	{

		Object tenantId = extractClaims(token).get("tenantId");
		if(tenantId instanceof Integer)
		{
			return ((Integer)tenantId).longValue();
		}

		return (Long)tenantId;

	}
	
	public String extractEmail(String token)
	{
		return extractClaims(token).get("email",String.class);
	}
	
	public String extractRole(String token)
	{
		return extractClaims(token).get("role",String.class);
	}
	
	public boolean isTokenValid(String token)
	{
		try {
			return !extractClaims(token).getExpiration().before(new Date());
		}catch(Exception e)
		{
			return false;
		}
	}

	public String generateChallengeToken(Long userId)
	{
		SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		long challenegExpiry = (5*60*1000);

		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("type","mfa_challenge")
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis()+challenegExpiry))
				.signWith(key)
				.compact();
	}

	public boolean isChallengeTokenValid(String token)
	{
		try {
			Claims claims = extractClaims(token);
			if(claims.getExpiration().before(new Date()))
			{
				return false;
			}
			return "mfa_challenge".equals(claims.get("type",String.class));
		}
		catch (Exception e)
		{
			return false;
		}
	}

	public Long extractChallengeUserId(String token)
	{
		return Long.parseLong(extractClaims(token).getSubject());
	}
	
}
