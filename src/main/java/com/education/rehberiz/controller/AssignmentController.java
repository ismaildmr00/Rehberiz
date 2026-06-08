package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.AssignmentRequest;
import com.education.rehberiz.dto.request.MissingCountRequest;
import com.education.rehberiz.dto.request.PhotoSubmissionRequest;
import com.education.rehberiz.dto.response.AssignmentResponse;
import com.education.rehberiz.service.AssignmentService;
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
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
@Tag(name = "4. Assignments", description = "Ödev yönetimi")
public class AssignmentController {

  private final AssignmentService assignmentService;

  // ─────────────────────────────────────────
  // GET /api/v1/assignments?studentId=2
  // Ödevleri listele
  // Öğretmen → studentId verirse o öğrencinin, vermezse hepsi
  // Öğrenci  → sadece kendi ödevleri
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Ödevleri listele",
      description = "Öğretmen studentId ile filtreleyebilir. Öğrenci sadece kendi ödevlerini görür."
  )
  public ResponseEntity<List<AssignmentResponse>> getAssignments(
      @RequestParam(required = false) Long studentId
  ) {
    log.info("GET /assignments studentId={}", studentId);
    return ResponseEntity.ok(assignmentService.getAssignments(studentId));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/assignments
  // Yeni ödev oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping
  @PreAuthorize("hasRole('1')")
  @Operation(summary = "Ödev oluştur", description = "Sadece öğretmen ödev oluşturabilir.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<AssignmentResponse> createAssignment(
      @Valid @RequestBody AssignmentRequest req
  ) {
    log.info("POST /assignments title={}", req.getTitle());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(assignmentService.createAssignment(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/assignments/{id}/complete
  // Ödevi tamamlandı işaretle — sadece öğrenci
  // ─────────────────────────────────────────
  @PutMapping("/{id}/complete")
  @PreAuthorize("hasRole('2')")
  @Operation(summary = "Ödevi tamamla", description = "Öğrenci ödevi tamamlandı olarak işaretler.")
  public ResponseEntity<Void> completeAssignment(@PathVariable Long id) {
    log.info("PUT /assignments/{}/complete", id);
    assignmentService.completeAssignment(id);
    return ResponseEntity.ok().build();
  }

  // ─────────────────────────────────────────
  // POST /api/v1/assignments/{id}/missing
  // Eksik sayısı ekle — sadece öğrenci
  // ─────────────────────────────────────────
  @PostMapping("/{id}/missing")
  @PreAuthorize("hasRole('2')")
  @Operation(summary = "Eksik sayısı ekle", description = "Öğrenci kaç soruyu atladığını bildirir.")
  public ResponseEntity<Void> addMissingCount(
      @PathVariable Long id,
      @Valid @RequestBody MissingCountRequest req
  ) {
    log.info("POST /assignments/{}/missing count={}", id, req.getCount());
    assignmentService.addMissingCount(id, req);
    return ResponseEntity.ok().build();
  }

  // ─────────────────────────────────────────
  // POST /api/v1/assignments/{id}/photo
  // Fotoğraf gönder — sadece öğrenci
  // ─────────────────────────────────────────
  @PostMapping("/{id}/photo")
  @PreAuthorize("hasRole('2')")
  @Operation(summary = "Fotoğraf gönder", description = "Öğrenci ödev fotoğrafı URL'i gönderir.")
  public ResponseEntity<Void> addPhotoSubmission(
      @PathVariable Long id,
      @Valid @RequestBody PhotoSubmissionRequest req
  ) {
    log.info("POST /assignments/{}/photo", id);
    assignmentService.addPhotoSubmission(id, req);
    return ResponseEntity.ok().build();
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/assignments/{id}
  // Ödev sil — sadece öğretmen
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('1')")
  @Operation(summary = "Ödev sil", description = "Sadece öğretmen ödev silebilir.")
  public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
    log.info("DELETE /assignments/{}", id);
    assignmentService.deleteAssignment(id);
    return ResponseEntity.noContent().build();
  }
}