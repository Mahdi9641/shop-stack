package com.example.shopstack.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
  private final SecretKey key;
  private final String issuer;
  private final long ttlSeconds;

  public JwtService(@Value("${app.jwt.secret}") String secret,
                    @Value("${app.jwt.issuer}") String issuer,
                    @Value("${app.jwt.ttlSeconds}") long ttlSeconds){
    this.key = Keys.hmacShaKeyFor(secret.getBytes());
    this.issuer = issuer;
    this.ttlSeconds = ttlSeconds;
  }

  public String generate(String subject, String role){
    Instant now = Instant.now();
    return Jwts.builder()
      .setSubject(subject)
      .setIssuer(issuer)
      .setIssuedAt(Date.from(now))
      .setExpiration(Date.from(now.plusSeconds(ttlSeconds)))
      .addClaims(Map.of("role", role))
      .signWith(key, SignatureAlgorithm.HS256).compact();
  }
}
