package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "topics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Konunun adı (örn: "Paragraf", "Türev")
  @Column(length = 200, nullable = false)
  private String name;

  // Dersin adı (örn: "Matematik", "Türkçe")
  @Column(length = 100)
  private String subject;

  // "TYT" veya "AYT"
  @Column(name = "exam_type", length = 10)
  private String examType;

  // Konunun sıralama numarası
  @Column(name = "order_index")
  private Integer orderIndex;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}