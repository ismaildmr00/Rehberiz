package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Program görevi ile öğrenci ilişkisi
// Hangi görev hangi öğrenciye atandı + tamamlandı mı?
@Entity
@Table(name = "program_task_student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(ProgramTaskStudentId.class)
public class ProgramTaskStudent {

  @Id
  @Column(name = "task_id")
  private Long taskId;

  @Id
  @Column(name = "user_id")
  private Long studentId;

  // Öğrenci bu görevi tamamladı mı?
  @Column(nullable = false)
  @Builder.Default
  private Boolean completed = false;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}