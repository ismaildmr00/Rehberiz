package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import lombok.NonNull;

// Kullanıcı bilgisi dönerken kullanılır
// Şifre ve hassas bilgiler burada YOK
@Data
@Builder
public class UserResponse {

  private Long id;
  private String name;
  private String email;
  private String role_id;

  // Sadece öğrenciler için dolu gelir
  private String goal;

  // Profil fotoğrafı
  private String avatarUrl;

  private LocalDateTime createdAt;
}