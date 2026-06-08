package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Randevu bilgisi dönerken kullanılır
@Data
@Builder
public class MeetingResponse {

  private Long id;
  private Long studentId;
  private String studentName;
  private String title;
  private LocalDate date;
  private LocalTime time;
  private Integer durationMin;
  private String status;
  private String type;
  private String link;
  private String notes;
  private LocalDateTime createdAt;
}