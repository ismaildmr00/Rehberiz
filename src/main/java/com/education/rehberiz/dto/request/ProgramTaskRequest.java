package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// Haftalık program görevi oluşturmak için
@Data
public class ProgramTaskRequest {

  @NotBlank(message = "Görev açıklaması boş olamaz")
  private String text;

  // 1=Pazartesi ... 7=Pazar
  @NotNull(message = "Gün bilgisi boş olamaz")
  @Min(value = 1, message = "Gün 1-7 arasında olmalı")
  @Max(value = 7, message = "Gün 1-7 arasında olmalı")
  private Integer dayOfWeek;

  // Haftanın Pazartesi tarihi
  @NotNull(message = "Hafta tarihi boş olamaz")
  private LocalDate weekDate;

  // Hangi öğrencilere atanacak
  private List<Long> studentIds;

  // Sınav görevi mi?
  private Boolean isExam = false;

  // "TYT" veya "AYT" — sadece sınav görevleri için
  @Pattern(regexp = "TYT|AYT|", message = "Sınav türü TYT veya AYT olmalı")
  private String examType;
}