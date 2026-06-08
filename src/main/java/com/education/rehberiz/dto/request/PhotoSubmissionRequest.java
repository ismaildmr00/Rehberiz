package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// Öğrencinin ödev fotoğrafı göndermesi için
@Data
public class PhotoSubmissionRequest {

  @NotBlank(message = "Fotoğraf URL'i boş olamaz")
  private String photoUrl;
}