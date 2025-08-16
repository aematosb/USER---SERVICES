package com.compustore.users_service.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import com.compustore.users_service.model.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  @Value("${jwt.secret}") private String secret;
  @Value("${jwt.expiration-minutes}") private long expiration;

  public String generate(String username, Role role) {
    Instant now = Instant.now();
    return Jwts.builder()
      .setSubject(username)
      .claim("role", role.name())
      .setIssuedAt(Date.from(now))
      .setExpiration(Date.from(now.plus(expiration, ChronoUnit.MINUTES)))
      .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
      .compact();
  }

  public Jws<Claims> parse(String token) {
    return Jwts.parserBuilder()
      .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
      .build()
      .parseClaimsJws(token);
  }
}
