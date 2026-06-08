package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

// Öğrencinin çalışma oturumu kaydetmesi için
@Data
public class StudySessionRequest {

  @NotBlank(message = "Ders adı boş olamaz")
  private String subject;

  @Pattern(regexp = "TYT|AYT", message = "Sınav türü TYT veya AYT olmalı")
  private String examType;

  // Alt konu — opsiyonel
  // örn: "Türev", "Sayılar"
  private String branchSubject;

  @NotNull(message = "Süre boş olamaz")
  @Min(value = 1, message = "Süre en az 1 saniye olmalı")
  private Integer durationSec;

  @NotNull(message = "Tarih boş olamaz")
  private LocalDate date;
}