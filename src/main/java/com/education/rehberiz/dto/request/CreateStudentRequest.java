package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Öğretmenin yeni öğrenci oluşturması için
@Data
public class CreateStudentRequest {

  @NotBlank(message = "Ad soyad boş olamaz")
  @Size(min = 2, max = 100, message = "Ad soyad 2-100 karakter olmalı")
  private String name;

  @NotBlank(message = "Email boş olamaz")
  @Email(message = "Geçerli bir email adresi girin")
  private String email;

  @NotBlank(message = "Şifre boş olamaz")
  @Size(min = 6, message = "Şifre en az 6 karakter olmalı")
  private String password;

  // Öğrencinin hedefi — opsiyonel
  // örn: "Tıp Fakültesi", "Hukuk"
  private String goal;
}