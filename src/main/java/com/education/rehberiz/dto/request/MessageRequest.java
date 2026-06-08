package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Mesaj göndermek için
@Data
public class MessageRequest {

  @NotNull(message = "Alıcı ID boş olamaz")
  private Long receiverId;

  @NotBlank(message = "Mesaj içeriği boş olamaz")
  private String content;
}