package com.education.rehberiz.security;

import com.education.rehberiz.exception.UnauthorizedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

  // ─────────────────────────────────────────
  // Token'dan gelen userId'yi döner
  // JwtFilter'da authentication.setDetails(userId) ile kaydedilmişti
  // ─────────────────────────────────────────
  public static Long getCurrentUserId() {
    Authentication auth = SecurityContextHolder
        .getContext()
        .getAuthentication();

    if (auth instanceof UsernamePasswordAuthenticationToken token) {
      Object details = token.getDetails();
      if (details instanceof Long userId) {
        return userId;
      }
    }
    throw new UnauthorizedException("Kimlik doğrulanamadı");
  }

  // ─────────────────────────────────────────
  // Mevcut kullanıcının rolünü döner
  // "ROLE_TEACHER" → "teacher" olarak döner
  // ─────────────────────────────────────────
  public static String getCurrentUserRole() {
    Authentication auth = SecurityContextHolder
        .getContext()
        .getAuthentication();

    return auth.getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .findFirst()
        .orElse("")
        .replace("ROLE_", "")    // "ROLE_TEACHER" → "TEACHER"
        .toLowerCase();          // "TEACHER" → "teacher"
  }

  // ─────────────────────────────────────────
  // Mevcut kullanıcı öğretmen mi?
  // ─────────────────────────────────────────
  public static boolean isTeacher() {
    return "teacher".equals(getCurrentUserRole());
  }

  // ─────────────────────────────────────────
  // Mevcut kullanıcı öğrenci mi?
  // ─────────────────────────────────────────
  public static boolean isStudent() {
    return "student".equals(getCurrentUserRole());
  }

  // ─────────────────────────────────────────
  // Mevcut kullanıcı belirli bir ID'ye sahip mi?
  // Service katmanında yetki kontrolü için kullanılır
  // ─────────────────────────────────────────
  public static boolean isCurrentUser(Long userId) {
    return getCurrentUserId().equals(userId);
  }

  // ─────────────────────────────────────────
  // Öğretmen VEYA kendi kaydı ise true döner
  // En sık kullanılan yetki kontrolü
  // ─────────────────────────────────────────
  public static boolean isTeacherOrSelf(Long userId) {
    return isTeacher() || isCurrentUser(userId);
  }
}