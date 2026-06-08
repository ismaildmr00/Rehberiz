package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Haftalık program görevleri
@Entity
@Table(name = "program_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Görev açıklaması
  @Column(columnDefinition = "TEXT", nullable = false)
  private String text;

  // Haftanın hangi günü? (1=Pazartesi ... 7=Pazar)
  @Column(name = "day_of_week")
  private Integer dayOfWeek;

  // Hangi haftaya ait? (haftanın Pazartesi tarihi)
  @Column(name = "week_date")
  private LocalDate weekDate;

  // Sınav görevi mi?
  @Column(name = "is_exam")
  @Builder.Default
  private Boolean isExam = false;

  // "TYT" veya "AYT" (sadece sınav görevleri için)
  @Column(name = "exam_type", length = 10)
  private String examType;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}