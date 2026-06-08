package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// Öğretmenin öğrencilere sınav ataması için
@Data
public class ExamAssignRequest {

  @NotNull(message = "Öğrenci listesi boş olamaz")
  private List<Long> studentIds;

  @NotBlank(message = "Sınav adı boş olamaz")
  private String examName;

  @NotNull(message = "Sınav tarihi boş olamaz")
  private LocalDate date;

  @NotBlank(message = "Sınav türü boş olamaz")
  @Pattern(regexp = "TYT|AYT", message = "Sınav türü TYT veya AYT olmalı")
  private String type;
}