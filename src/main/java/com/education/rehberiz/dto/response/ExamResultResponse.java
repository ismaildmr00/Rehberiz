package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Sınav sonucu dönerken kullanılır
@Data
@Builder
public class ExamResultResponse {

  private Long id;
  private Long studentId;
  private String studentName;
  private String examName;
  private LocalDate date;
  private String type;
  private Integer correct;
  private Integer wrong;
  private Integer empty;

  // Net = doğru - (yanlış / 4)
  private BigDecimal net;

  private LocalDateTime createdAt;
}