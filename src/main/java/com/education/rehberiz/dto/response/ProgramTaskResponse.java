package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// Haftalık program görevi dönerken kullanılır
@Data
@Builder
public class ProgramTaskResponse {

  private Long id;
  private String text;
  private Integer dayOfWeek;
  private LocalDate weekDate;
  private Boolean isExam;
  private String examType;

  // Bu göreve atanan öğrenciler ve durumları
  private List<ProgramTaskStudentInfo> students;
}