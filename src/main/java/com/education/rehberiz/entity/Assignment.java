package com.education.rehberiz.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Ödev başlığı
  @Column(length = 255, nullable = false)
  private String title;

  // Ödev açıklaması
  @Column(columnDefinition = "TEXT")
  private String description;

  // Teslim tarihi
  @Column(name = "due_date")
  private LocalDate dueDate;

  // Program'dan mı geldi?
  @Column(name = "from_program")
  @Builder.Default
  private Boolean fromProgram = false;

  // Haftanın hangi günü (1=Pazartesi ... 7=Pazar)
  @Column(name = "day_of_week")
  private Integer dayOfWeek;

  // Sınav ödevi mi?
  @Column(name = "exam_assignment")
  @Builder.Default
  private Boolean examAssignment = false;

  // "TYT" veya "AYT" (sadece sınav ödevleri için)
  @Column(name = "exam_type", length = 10)
  private String examType;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "assignment_student",
      joinColumns = @JoinColumn(name = "assignment_id"),
      inverseJoinColumns = @JoinColumn(name = "student_id")
  )
  private Set<User> assignedStudents = new HashSet<>();

}