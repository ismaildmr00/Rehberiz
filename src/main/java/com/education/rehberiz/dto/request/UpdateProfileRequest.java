package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

// Kullanıcının kendi profilini güncellemesi için
@Data
public class UpdateProfileRequest {

  @Size(min = 2, max = 100, message = "Ad soyad 2-100 karakter olmalı")
  private String name;

  // Sadece öğrenciler için anlamlı
  private String goal;

  // Profil fotoğrafı URL'i
  private String avatarUrl;
}