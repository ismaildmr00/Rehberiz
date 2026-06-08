package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

// Ödev yanıtı içinde her öğrencinin durumu
@Data
@Builder
public class AssignmentStudentInfo {

  private Long studentId;
  private String studentName;

  // Bu öğrenci ödevi tamamladı mı?
  private Boolean completed;
}