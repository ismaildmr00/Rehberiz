package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Çalışma oturumu dönerken kullanılır
@Data
@Builder
public class StudySessionResponse {

  private Long id;
  private Long studentId;
  private String studentName;
  private String subject;
  private String examType;
  private String branchSubject;

  // Saniye cinsinden süre
  private Integer durationSec;

  private LocalDate date;
  private LocalDateTime createdAt;
}