package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_topic_progress")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(StudentTopicProgressId.class)
public class StudentTopicProgress {

  // Hangi öğrenci
  @Id
  @Column(name = "user_id")
  private Long studentId;

  // Hangi konu
  @Id
  @Column(name = "topic_id")
  private Long topicId;

  // Konu tamamlandı mı?
  @Column(nullable = false)
  private Boolean completed = false;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}