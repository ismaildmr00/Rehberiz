package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Mesajlaşma tablosu
@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Mesajı gönderen
  @Column(name = "user_id", nullable = false)
  private Long senderId;

  // Mesajı alan
  @Column(name = "receiver_id", nullable = false)
  private Long receiverId;

  // Mesaj içeriği
  @Column(columnDefinition = "TEXT", nullable = false)
  private String content;

  // Mesajın gönderilme zamanı
  @Column(nullable = false)
  private LocalDateTime timestamp;

  // Okundu mu?
  @Column(nullable = false)
  @Builder.Default
  private Boolean read = false;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}