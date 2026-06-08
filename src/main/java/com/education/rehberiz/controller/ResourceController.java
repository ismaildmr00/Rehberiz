package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.ResourceRequest;
import com.education.rehberiz.dto.response.ResourceResponse;
import com.education.rehberiz.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
@Tag(name = "10. Resources", description = "Kaynak paylaşım yönetimi")
public class ResourceController {

  private final ResourceService resourceService;

  // ─────────────────────────────────────────
  // GET /api/v1/resources
  // Kaynakları listele
  // Öğretmen → tümünü
  // Öğrenci  → sadece kendine paylaşılanları
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Kaynakları listele",
      description = "Öğretmen tüm kaynakları, öğrenci sadece kendine paylaşılanları görür."
  )
  public ResponseEntity<List<ResourceResponse>> getResources() {
    log.info("GET /resources");
    return ResponseEntity.ok(resourceService.getResources());
  }

  // ─────────────────────────────────────────
  // POST /api/v1/resources
  // Kaynak ekle — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(
      summary = "Kaynak ekle",
      description = "Sadece öğretmen kaynak ekleyebilir. sharedWith öğrenci ID listesidir."
  )
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<ResourceResponse> createResource(
      @Valid @RequestBody ResourceRequest req
  ) {
    log.info("POST /resources title={}", req.getTitle());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(resourceService.createResource(req));
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/resources/{id}
  // Kaynak sil
  // Öğretmen → her kaynağı
  // Yükleyen → kendi yüklediğini
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @Operation(
      summary = "Kaynak sil",
      description = "Öğretmen her kaynağı, yükleyen kendi kaynağını silebilir."
  )
  public ResponseEntity<Void> deleteResource(@PathVariable Long id) {
    log.info("DELETE /resources/{}", id);
    resourceService.deleteResource(id);
    return ResponseEntity.noContent().build();
  }
}