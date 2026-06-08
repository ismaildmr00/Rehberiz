package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Konu tamamlandı/tamamlanmadı işaretlemek için
@Data
public class TopicProgressRequest {

  @NotNull(message = "Öğrenci ID boş olamaz")
  private Long studentId;

  @NotNull(message = "Tamamlandı bilgisi boş olamaz")
  private Boolean completed;
}