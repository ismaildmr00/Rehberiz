package com.education.rehberiz.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Öğretmenin paylaştığı kaynaklar (PDF, video vb.)
@Entity
@Table(name = "resources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // Yükleyen kişi (öğretmen)
  @Column(name = "uploaded_by", nullable = false)
  private Long uploadedBy;

  // Kaynak başlığı
  @Column(length = 200, nullable = false)
  private String title;

  // Kaynak açıklaması
  @Column(columnDefinition = "TEXT")
  private String description;

  // "pdf", "video", "image", "link"
  @Column(name = "file_type", length = 30)
  private String fileType;

  // Dosya URL'i
  @Column(name = "file_url", columnDefinition = "TEXT")
  private String fileUrl;

  // Yüklenme tarihi
  @Column(name = "uploaded_at")
  private LocalDate uploadedAt;

  // Kimlere paylaşıldı? JSON formatında: ["2","3","4"]
  // PostgreSQL TEXT[] yerine JSON string saklıyoruz
  // Ekstra bağımlılık gerekmez
  @Column(name = "shared_with", columnDefinition = "TEXT")
  private String sharedWith;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}