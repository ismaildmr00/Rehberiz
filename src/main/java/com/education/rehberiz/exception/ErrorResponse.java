package com.education.rehberiz.exception;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

// API hata yanıtı için standart format
@Data
@Builder
public class ErrorResponse {

  // HTTP durum kodu (400, 403, 404, 500 vb.)
  private int status;

  // Kısa hata adı ("Bad Request", "Not Found" vb.)
  private String error;

  // Detaylı hata mesajı
  private String message;

  // Hatanın oluştuğu zaman
  private LocalDateTime timestamp;

  // Hangi endpoint'te hata oluştu
  private String path;
}