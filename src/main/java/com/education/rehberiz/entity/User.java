package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Kullanıcı adı soyadı
  @Column(length = 100, nullable = false)
  private String name;

  // Giriş için kullanılacak email, benzersiz olmalı
  @Column(length = 100, nullable = false, unique = true)
  private String email;

  // BCrypt ile şifrelenmiş parola
  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  // "teacher" veya "student"
  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "role_id", nullable = false)
  private Role role;

  // Sadece öğrenci için — hedef bölüm/fakülte
  @Column(columnDefinition = "TEXT")
  private String goal;

  // Profil fotoğrafı URL'i (opsiyonel)
  @Column(name = "avatar_url", columnDefinition = "TEXT")
  private String avatarUrl;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}