package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

// Kaynak yüklemek için
@Data
public class ResourceRequest {

  @NotBlank(message = "Kaynak başlığı boş olamaz")
  private String title;

  // Açıklama — opsiyonel
  private String description;

  // "pdf", "video", "image", "link"
  private String fileType;

  @NotBlank(message = "Dosya URL'i boş olamaz")
  private String fileUrl;

  // Hangi öğrencilerle paylaşılacak
  // örn: ["2", "3", "4"] — öğrenci ID'leri
  private List<String> sharedWith;
}