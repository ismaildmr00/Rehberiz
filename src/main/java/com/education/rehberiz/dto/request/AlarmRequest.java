package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

// Alarm oluşturmak için
@Data
public class AlarmRequest {

  @NotBlank(message = "Alarm başlığı boş olamaz")
  private String title;

  @NotNull(message = "Alarm zamanı boş olamaz")
  private LocalDateTime datetime;

  // "exam", "meeting", "study", "general"
  private String type;
}