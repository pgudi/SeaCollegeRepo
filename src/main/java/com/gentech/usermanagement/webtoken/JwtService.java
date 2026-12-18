package com.gentech.usermanagement.webtoken;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
@Service
public class JwtService {
	private static final String secret="7F6B5100BD33C3F955A1685D566415413E8FCEAB5160779E2561CD465884ED87B8F341C0AF4AFB69940134347CD1F5B09EE35A6CA9541381B3057CAD2B992309";
    private static final long validity=TimeUnit.MINUTES.toMillis(15);
	
	public String generateToken(UserDetails userDetails)
	{
		Map<String,String> claims=new HashMap<>();
		claims.put("issuer", "http://www.gentechacademy.com");
		return Jwts.builder()
		.claims(claims)
		.subject(userDetails.getUsername())
		.issuedAt(Date.from(Instant.now()))
		.expiration(Date.from(Instant.now().plusMillis(validity)))
		.signWith(generateKey())
		.compact();
	}
	
	public SecretKey generateKey()
	{
		byte[] decodedKey=Base64.getDecoder().decode(secret);
		return Keys.hmacShaKeyFor(decodedKey);
	}

	public String extractUser(String jwt) {
		Claims claims=Jwts.parser()
				.verifyWith(generateKey())
				.build()
				.parseSignedClaims(jwt)
				.getPayload();
			return claims.getSubject();
		
	}

	public boolean isTokenValid(String jwt) {
		Claims claims=Jwts.parser()
				.verifyWith(generateKey())
				.build()
				.parseSignedClaims(jwt)
				.getPayload();
		return claims.getExpiration().after(Date.from(Instant.now()));
	}
}
