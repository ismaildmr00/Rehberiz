package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

// Tek bir mesaj dönerken kullanılır
@Data
@Builder
public class MessageResponse {

  private Long id;
  private Long senderId;
  private String senderName;
  private Long receiverId;
  private String receiverName;
  private String content;
  private LocalDateTime timestamp;

  // Okundu mu?
  private Boolean read;
}