package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

// Mesaj listesinde kişi kartı olarak döner
// Kimin son mesajı ne? Kaç okunmamış var?
@Data
@Builder
public class ContactResponse {

  private Long userId;
  private String name;
  private String role;
  private String avatarUrl;

  // Son mesaj önizlemesi
  private String lastMessage;

  // Okunmamış mesaj sayısı
  private Long unreadCount;
}