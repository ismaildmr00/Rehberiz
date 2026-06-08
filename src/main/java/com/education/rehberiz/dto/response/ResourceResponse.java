package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

// Kaynak bilgisi dönerken kullanılır
@Data
@Builder
public class ResourceResponse {

  private Long id;
  private Long uploadedBy;
  private String uploaderName;
  private String title;
  private String description;
  private String fileType;
  private String fileUrl;
  private LocalDate uploadedAt;

  // Paylaşılan öğrenci ID'leri
  // örn: ["2", "3", "4"]
  private List<String> sharedWith;
}