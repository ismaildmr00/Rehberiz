package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Öğretmen-öğrenci görüşme randevuları
@Entity
@Table(name = "meetings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Meeting {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Hangi öğrenciyle görüşme?
// DOĞRU YAKLAŞIM
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User student;

  // Görüşme başlığı
  @Column(length = 200, nullable = false)
  private String title;

  // Görüşme tarihi
  private LocalDate date;

  // Görüşme saati
  private LocalTime time;

  // Kaç dakika sürecek?
  @Column(name = "duration_min")
  private Integer durationMin;

  // "scheduled", "completed", "cancelled"
  @Column(length = 20)
  private String status;

  // "online" veya "face_to_face"
  @Column(length = 20)
  private String type;

  // Online görüşme linki (Zoom, Meet vb.)
  @Column(columnDefinition = "TEXT")
  private String link;

  // Görüşme notları
  @Column(columnDefinition = "TEXT")
  private String notes;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}