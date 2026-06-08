package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// Randevu durumunu güncellemek için
@Data
public class MeetingStatusRequest {

  @NotBlank(message = "Durum boş olamaz")
  @Pattern(
      regexp = "scheduled|completed|cancelled",
      message = "Durum: scheduled, completed veya cancelled olmalı"
  )
  private String status;
}