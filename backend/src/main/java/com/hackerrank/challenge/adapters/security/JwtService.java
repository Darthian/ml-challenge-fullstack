package com.hackerrank.challenge.adapters.security;

import com.hackerrank.challenge.adapters.persistence.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final SecretKey key;
  private final long expirationSeconds;

  public JwtService(@Value("${security.jwt.secret}") String secret,
      @Value("${security.jwt.expiration-seconds}") long expirationSeconds) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expirationSeconds = expirationSeconds;
  }

  public String createAccessToken(UserEntity user) {
    Instant now = Instant.now();
    return Jwts.builder().subject(user.getUsername()).claim("userId", user.getId())
        .claim("role", user.getRole().name()).issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(expirationSeconds))).signWith(key).compact();
  }

  public CurrentUser parse(String token) {
    Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    return new CurrentUser(claims.get("userId", Long.class), claims.getSubject(),
        com.hackerrank.challenge.domain.model.UserRole.valueOf(claims.get("role", String.class)));
  }

  public long getExpirationSeconds() {
    return expirationSeconds;
  }
}