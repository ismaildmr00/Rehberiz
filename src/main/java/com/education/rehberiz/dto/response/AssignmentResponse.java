package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Ödev bilgisi dönerken kullanılır
@Data
@Builder
public class AssignmentResponse {

  private Long id;
  private String title;
  private String description;
  private LocalDate dueDate;
  private Boolean fromProgram;
  private Integer dayOfWeek;
  private Boolean examAssignment;
  private String examType;
  private LocalDateTime createdAt;

  // Bu ödeve atanan öğrenciler ve durumları
  private List<AssignmentStudentInfo> students;
}