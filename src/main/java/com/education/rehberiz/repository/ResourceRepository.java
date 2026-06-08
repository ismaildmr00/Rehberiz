package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

  // Belirli öğretmenin yüklediği kaynakları getir
  List<Resource> findByUploadedBy(Long uploadedBy);

  // Dosya türüne göre getir (örn: "pdf", "video")
  List<Resource> findByFileType(String fileType);
}