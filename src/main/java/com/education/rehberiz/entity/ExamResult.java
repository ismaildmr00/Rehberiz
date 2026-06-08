package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Sınav sonuçları tablosu
@Entity
@Table(name = "exam_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResult {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long studentId;

  // Sınav adı (örn: "Deneme-1", "Ankara TYT Denemesi")
  @Column(name = "exam_name", length = 100)
  private String examName;

  // Sınav tarihi
  private LocalDate date;

  // "TYT" veya "AYT"
  @Column(length = 10)
  private String type;

  // Doğru sayısı
  private Integer correct;

  // Yanlış sayısı
  private Integer wrong;

  // Boş sayısı
  private Integer empty;

  // Net = doğru - (yanlış / 4)
  @Column(precision = 5, scale = 2)
  private BigDecimal net;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}