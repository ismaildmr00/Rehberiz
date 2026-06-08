package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

// Konu bilgisi dönerken kullanılır
@Data
@Builder
public class TopicResponse {

  private Long id;
  private String name;
  private String subject;
  private String examType;
  private Integer orderIndex;

  // Öğrenci için: bu konuyu tamamladı mı?
  // Öğretmen için: null gelir
  private Boolean completed;
}