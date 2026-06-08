package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// Yeni konu oluşturmak için
@Data
public class TopicRequest {

  @NotBlank(message = "Konu adı boş olamaz")
  private String name;

  // Hangi ders
  @NotBlank(message = "Ders adı boş olamaz")
  private String subject;

  // Sadece "TYT" veya "AYT" kabul edilir
  @NotBlank(message = "Sınav türü boş olamaz")
  @Pattern(regexp = "TYT|AYT", message = "Sınav türü TYT veya AYT olmalı")
  private String examType;

  // Sıralama numarası
  private Integer orderIndex;
}