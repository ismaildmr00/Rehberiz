package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Öğrencinin ödev için gönderdiği fotoğraf
@Entity
@Table(name = "assignment_photo_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentPhotoSubmission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "assignment_id", nullable = false)
  private Long assignmentId;

  @Column(name = "user_id", nullable = false)
  private Long studentId;

  // Fotoğraf URL'i
  @Column(name = "photo_url", columnDefinition = "TEXT")
  private String photoUrl;

  // Gönderilme zamanı
  @Column(name = "submitted_at")
  private LocalDateTime submittedAt;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}