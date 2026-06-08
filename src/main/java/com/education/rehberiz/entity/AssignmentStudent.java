package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Ödev ile öğrenci arasındaki ilişki tablosu
// Hangi ödev hangi öğrenciye atandı + tamamlandı mı?
@Entity
@Table(name = "assignment_student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(AssignmentStudentId.class)
public class AssignmentStudent {

  @Id
  @Column(name = "assignment_id")
  private Long assignmentId;

  @Id
  @Column(name = "user_id")
  private Long studentId;

  // Öğrenci bu ödevi tamamladı mı?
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