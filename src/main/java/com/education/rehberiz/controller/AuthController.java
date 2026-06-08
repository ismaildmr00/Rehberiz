package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.LoginRequest;
import com.education.rehberiz.dto.request.RegisterRequest;
import com.education.rehberiz.dto.response.AuthResponse;
import com.education.rehberiz.dto.response.UserResponse;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.security.JwtUtil;
import com.education.rehberiz.security.SecurityUtils;
import com.education.rehberiz.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Auth", description = "Giriş ve kayıt işlemleri")
public class AuthController {

  private final UserService     userService;
  private final JwtUtil         jwtUtil;
  private final PasswordEncoder passwordEncoder;

  @PostMapping("/login")
  @Operation(summary = "Giriş yap", description = "Email ve şifre ile giriş. JWT token döner.")
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
    log.info("Login isteği: email={}", req.getEmail());

    User user = userService.findByEmail(req.getEmail());

    if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
      throw new UnauthorizedException("Email veya şifre hatalı");
    }

    // YENİ SİSTEM: Rolün adını Role entity'si içinden alıyoruz
    String token = jwtUtil.generateToken(
        user.getEmail(),
        user.getRole().getRoleName(), // Güncellendi
        user.getId()
    );

    log.info("Login başarılı: userId={}, role={}", user.getId(), user.getRole().getRoleName());

    return ResponseEntity.ok(
        AuthResponse.builder()
            .token(token)
            .user(userService.toResponse(user))
            .build()
    );
  }

  @PostMapping("/register")
  @Operation(summary = "Kayıt ol", description = "Yeni öğretmen veya öğrenci kaydı.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
    log.info("Register isteği: email={}, role={}", req.getEmail(), req.getRole());

    UserResponse response = userService.registerTeacher(req);

    log.info("Kayıt başarılı: userId={}", response.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/me")
  @Operation(summary = "Benim bilgilerim", description = "Token'dan kullanıcı bilgisi döner.")
  public ResponseEntity<UserResponse> me() {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Me isteği: userId={}", currentUserId);

    User user = userService.findById(currentUserId);
    return ResponseEntity.ok(userService.toResponse(user));
  }
}