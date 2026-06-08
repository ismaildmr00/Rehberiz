package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// Yeni ödev oluşturmak için
@Data
public class AssignmentRequest {

  @NotBlank(message = "Ödev başlığı boş olamaz")
  private String title;

  // Ödev açıklaması — opsiyonel
  private String description;

  // Hangi öğrencilere atanacak
  private List<Long> studentIds;

  // Teslim tarihi — opsiyonel
  private LocalDate dueDate;

  // Program'dan mı geliyor?
  private Boolean fromProgram = false;

  // Haftanın hangi günü (1-7)
  private Integer dayOfWeek;

  // Sınav ödevi mi?
  private Boolean examAssignment = false;

  // "TYT" veya "AYT" — sadece sınav ödevleri için
  @Pattern(regexp = "TYT|AYT|", message = "Sınav türü TYT veya AYT olmalı")
  private String examType;
}