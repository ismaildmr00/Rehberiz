package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

// Öğretmenin randevu oluşturması için
@Data
public class MeetingRequest {

  @NotNull(message = "Öğrenci ID boş olamaz")
  private Long studentId;

  @NotBlank(message = "Başlık boş olamaz")
  private String title;

  @NotNull(message = "Tarih boş olamaz")
  private LocalDate date;

  @NotNull(message = "Saat boş olamaz")
  private LocalTime time;

  // Kaç dakika sürecek?
  private Integer durationMin;

  // Varsayılan: "scheduled"
  // "scheduled", "completed", "cancelled"
  private String status = "scheduled";

  // "online" veya "face_to_face"
  private String type;

  // Online ise görüşme linki — opsiyonel
  private String link;

  // Görüşme notları — opsiyonel
  private String notes;
}