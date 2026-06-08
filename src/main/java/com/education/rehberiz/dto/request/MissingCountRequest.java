package com.education.rehberiz.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Öğrencinin ödevde kaç soru atladığını bildirmesi için
@Data
public class MissingCountRequest {

  @NotNull(message = "Eksik sayısı boş olamaz")
  @Min(value = 0, message = "Eksik sayısı 0 veya daha büyük olmalı")
  private Integer count;
}