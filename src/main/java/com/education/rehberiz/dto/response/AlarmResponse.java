package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

// Alarm bilgisi dönerken kullanılır
@Data
@Builder
public class AlarmResponse {

  private Long id;
  private Long userId;
  private String title;
  private LocalDateTime datetime;
  private String type;
  private Boolean active;
  private LocalDateTime createdAt;
}