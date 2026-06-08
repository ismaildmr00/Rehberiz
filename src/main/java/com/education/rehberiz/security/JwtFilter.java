package com.education.rehberiz.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;

  // ─────────────────────────────────────────
  // Her HTTP isteğinde bir kez çalışır
  // Header'dan token alır, doğrular, context'e yazar
  // ─────────────────────────────────────────
  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {

    // 1. Header'dan token'ı al
    String authHeader = request.getHeader("Authorization");

    // 2. Header yoksa veya "Bearer " ile başlamıyorsa geç
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    // 3. "Bearer " kısmını at, sadece token'ı al
    String token = authHeader.substring(7);

    // 4. Token geçerli mi?
    if (!jwtUtil.isTokenValid(token)) {
      log.warn("Geçersiz JWT token — URL: {}", request.getRequestURI());
      filterChain.doFilter(request, response);
      return;
    }

    // 5. Token'dan bilgileri çıkar
    String email  = jwtUtil.extractEmail(token);
    String role   = jwtUtil.extractRole(token).toUpperCase(); // "teacher" → "TEACHER"
    Long   userId = jwtUtil.extractUserId(token);

    log.debug("JWT doğrulandı — email={}, role={}, userId={}", email, role, userId);

    // 6. Spring Security için Authentication nesnesi oluştur
    //    "ROLE_TEACHER" veya "ROLE_STUDENT" olarak set ediliyor
    //    @PreAuthorize("hasRole('TEACHER')") → otomatik "ROLE_" prefix ekler → uyumlu
    var authentication = new UsernamePasswordAuthenticationToken(
        email,                                                    // principal
        null,                                                     // credentials (şifre gerekmez)
        List.of(new SimpleGrantedAuthority("ROLE_" + role))      // yetkiler
    );

    // 7. userId'yi details'e yaz — service katmanında getCurrentUserId() ile okunacak
    authentication.setDetails(userId);

    // 8. SecurityContext'e kaydet
    SecurityContextHolder.getContext().setAuthentication(authentication);

    // 9. Bir sonraki filter'a geç
    filterChain.doFilter(request, response);
  }
}