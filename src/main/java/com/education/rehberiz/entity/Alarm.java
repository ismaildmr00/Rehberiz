package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Kullanıcı alarm/hatırlatıcıları
@Entity
@Table(name = "alarms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alarm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Kimin alarmı?
  @Column(name = "user_id", nullable = false)
  private Long userId;

  // Alarm başlığı
  @Column(length = 200, nullable = false)
  private String title;

  // Ne zaman çalacak?
  @Column(nullable = false)
  private LocalDateTime datetime;

  // "exam", "meeting", "study", "general"
  @Column(length = 20)
  private String type;

  // Aktif mi?
  @Column(nullable = false)
  @Builder.Default
  private Boolean active = true;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}