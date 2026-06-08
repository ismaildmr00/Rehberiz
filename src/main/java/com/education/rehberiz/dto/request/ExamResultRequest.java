package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

// Sınav sonucu eklemek için
@Data
public class ExamResultRequest {

  // Öğretmen başkası adına ekleyebilir
  // Öğrenci eklerse bu alan null kalır, kendi ID'si kullanılır
  private Long studentId;

  @NotBlank(message = "Sınav adı boş olamaz")
  private String examName;

  @NotNull(message = "Sınav tarihi boş olamaz")
  private LocalDate date;

  @NotBlank(message = "Sınav türü boş olamaz")
  @Pattern(regexp = "TYT|AYT", message = "Sınav türü TYT veya AYT olmalı")
  private String type;

  @Min(value = 0, message = "Doğru sayısı 0 veya daha büyük olmalı")
  private Integer correct;

  @Min(value = 0, message = "Yanlış sayısı 0 veya daha büyük olmalı")
  private Integer wrong;

  @Min(value = 0, message = "Boş sayısı 0 veya daha büyük olmalı")
  private Integer empty;
}