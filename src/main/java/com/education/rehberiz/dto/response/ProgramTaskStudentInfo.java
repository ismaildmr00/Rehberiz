package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

// Program görevi yanıtı içinde her öğrencinin durumu
@Data
@Builder
public class ProgramTaskStudentInfo {

  private Long studentId;
  private String studentName;

  // Bu öğrenci görevi tamamladı mı?
  private Boolean completed;
}