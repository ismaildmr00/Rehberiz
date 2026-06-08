package com.education.rehberiz.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Component
public class JwtUtil {

  @Value("${app.jwt.secret}")
  private String secret;

  @Value("${app.jwt.expiration-ms}")
  private long expirationMs;

  // 0.12.x → SecretKey kullanıyoruz
  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(secret.getBytes());
  }

  public String generateToken(String email, String role, Long userId) {
    log.debug("JWT token üretiliyor: email={}, role={}, userId={}", email, role, userId);

    return Jwts.builder()
        .subject(email)                 // 0.12.x → setSubject yerine subject
        .claim("role", role)
        .claim("userId", userId)
        .issuedAt(new Date())           // 0.12.x → setIssuedAt yerine issuedAt
        .expiration(                    // 0.12.x → setExpiration yerine expiration
            new Date(System.currentTimeMillis() + expirationMs)
        )
        .signWith(getSigningKey())       // 0.12.x → algoritma otomatik seçilir
        .compact();
  }

  public Claims extractAllClaims(String token) {
    return Jwts.parser()                    // 0.12.x → parserBuilder yerine parser
        .verifyWith(getSigningKey())     // 0.12.x → setSigningKey yerine verifyWith
        .build()
        .parseSignedClaims(token)       // 0.12.x → parseClaimsJws yerine parseSignedClaims
        .getPayload();                  // 0.12.x → getBody yerine getPayload
  }

  public String extractEmail(String token) {
    return extractAllClaims(token).getSubject();
  }

  public String extractRole(String token) {
    return extractAllClaims(token).get("role", String.class);
  }

  public Long extractUserId(String token) {
    return extractAllClaims(token).get("userId", Long.class);
  }

  public boolean isTokenValid(String token) {
    try {
      extractAllClaims(token);
      return true;
    } catch (ExpiredJwtException e) {
      log.warn("JWT süresi dolmuş: {}", e.getMessage());
    } catch (UnsupportedJwtException e) {
      log.warn("JWT desteklenmiyor: {}", e.getMessage());
    } catch (MalformedJwtException e) {
      log.warn("JWT bozuk: {}", e.getMessage());
    } catch (SignatureException e) {
      log.warn("JWT imzası geçersiz: {}", e.getMessage());
    } catch (IllegalArgumentException e) {
      log.warn("JWT boş: {}", e.getMessage());
    }
    return false;
  }
}