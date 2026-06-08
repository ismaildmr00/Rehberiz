package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Öğrencinin çalışma oturumları
@Entity
@Table(name = "study_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudySession {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long studentId;

  // Çalışılan ders (örn: "Matematik")
  @Column(length = 100)
  private String subject;

  // "TYT" veya "AYT"
  @Column(name = "exam_type", length = 10)
  private String examType;

  // Alt konu (örn: "Türev", "Sayılar")
  @Column(name = "branch_subject", length = 100)
  private String branchSubject;

  // Çalışma süresi — saniye cinsinden
  @Column(name = "duration_sec")
  private Integer durationSec;

  // Çalışılan tarih
  private LocalDate date;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}