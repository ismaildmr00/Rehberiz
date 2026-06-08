package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.ResourceRequest;
import com.education.rehberiz.dto.response.ResourceResponse;
import com.education.rehberiz.entity.Resource;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.repository.ResourceRepository;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceService {

  private final ResourceRepository resourceRepository;
  private final UserRepository     userRepository;
  private final ObjectMapper       objectMapper;

  // ─────────────────────────────────────────
  // Kaynakları getir
  // Öğretmen → tüm kaynakları görebilir
  // Öğrenci  → sadece kendine paylaşılanları görebilir
  // ─────────────────────────────────────────
  public List<ResourceResponse> getResources() {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Kaynaklar getiriliyor: userId={}, isTeacher={}", currentUserId, isTeacher);

    return resourceRepository.findAll().stream()
        .filter(resource -> {
          // Öğretmen her şeyi görebilir
          if (isTeacher) return true;
          // Öğrenci sadece kendine paylaşılanları görebilir
          List<String> sharedWith = parseSharedWith(resource.getSharedWith());
          return sharedWith.contains(String.valueOf(currentUserId));
        })
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Kaynak ekle — sadece öğretmen
  // ─────────────────────────────────────────
  public ResourceResponse createResource(ResourceRequest req) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Kaynak oluşturuluyor: userId={}, title={}", currentUserId, req.getTitle());

    Resource resource = Resource.builder()
        .uploadedBy(currentUserId)
        .title(req.getTitle())
        .description(req.getDescription())
        .fileType(req.getFileType())
        .fileUrl(req.getFileUrl())
        .uploadedAt(LocalDate.now())
        .sharedWith(serializeSharedWith(req.getSharedWith()))
        .build();

    Resource saved = resourceRepository.save(resource);
    log.info("Kaynak oluşturuldu: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Kaynak sil
  // Öğretmen → her kaynağı silebilir
  // Yükleyen → kendi yüklediğini silebilir
  // ─────────────────────────────────────────
  public void deleteResource(Long id) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Kaynak siliniyor: id={}", id);

    Resource resource = resourceRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Kaynak bulunamadı: id=" + id
        ));

    // Öğretmen değilse ve yükleyen de değilse engelle
    if (!isTeacher && !resource.getUploadedBy().equals(currentUserId)) {
      throw new UnauthorizedException("Bu kaynağı silme yetkiniz yok");
    }

    resourceRepository.deleteById(id);
    log.info("Kaynak silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // JSON string → List<String>
  // sharedWith alanını parse eder
  // ─────────────────────────────────────────
  private List<String> parseSharedWith(String json) {
    if (json == null || json.isBlank()) return new ArrayList<>();
    try {
      return objectMapper.readValue(json, new TypeReference<List<String>>() {});
    } catch (Exception e) {
      log.warn("sharedWith parse hatası: {}", e.getMessage());
      return new ArrayList<>();
    }
  }

  // ─────────────────────────────────────────
  // List<String> → JSON string
  // sharedWith alanını serialize eder
  // ─────────────────────────────────────────
  private String serializeSharedWith(List<String> list) {
    if (list == null || list.isEmpty()) return "[]";
    try {
      return objectMapper.writeValueAsString(list);
    } catch (Exception e) {
      log.warn("sharedWith serialize hatası: {}", e.getMessage());
      return "[]";
    }
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private ResourceResponse toResponse(Resource r) {
    String uploaderName = userRepository.findById(r.getUploadedBy())
        .map(User::getName)
        .orElse("Bilinmiyor");

    return ResourceResponse.builder()
        .id(r.getId())
        .uploadedBy(r.getUploadedBy())
        .uploaderName(uploaderName)
        .title(r.getTitle())
        .description(r.getDescription())
        .fileType(r.getFileType())
        .fileUrl(r.getFileUrl())
        .uploadedAt(r.getUploadedAt())
        .sharedWith(parseSharedWith(r.getSharedWith()))
        .build();
  }
}