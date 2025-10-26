package edu.nu.owaspapivulnlab.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.ttl-seconds}")
    private long ttlSeconds;

    // FIX API8-Security Misconfiguration: Enhanced JWT generation with stronger security
    public String issue(String subject, Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        
        // FIX API8: Use stronger key generation if secret is too weak
        SecretKey key = secret.length() >= 32 ? 
            Keys.hmacShaKeyFor(secret.getBytes()) : 
            Keys.secretKeyFor(SignatureAlgorithm.HS256);
        
        return Jwts.builder()
                .setSubject(subject)
                .addClaims(claims)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ttlSeconds * 1000))
                // FIX API8: Add issuer and audience for better validation
                .setIssuer("owasp-api-lab")
                .setAudience("api-users")
                // FIX API8: Add unique token ID to prevent replay attacks
                .setId(java.util.UUID.randomUUID().toString())
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
