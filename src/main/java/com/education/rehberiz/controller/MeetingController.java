package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.MeetingRequest;
import com.education.rehberiz.dto.request.MeetingStatusRequest;
import com.education.rehberiz.dto.response.MeetingResponse;
import com.education.rehberiz.service.MeetingService;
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
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
@Tag(name = "7. Meetings", description = "Randevu yönetimi")
public class MeetingController {

  private final MeetingService meetingService;

  // ─────────────────────────────────────────
  // GET /api/v1/meetings?status=scheduled
  // Randevuları listele
  // Öğretmen → tümünü, status filtresi opsiyonel
  // Öğrenci  → sadece kendi randevuları
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Randevuları listele",
      description = "status filtresi opsiyonel. Öğrenci sadece kendi randevularını görür."
  )
  public ResponseEntity<List<MeetingResponse>> getMeetings(
      @RequestParam(required = false) String status
  ) {
    log.info("GET /meetings status={}", status);
    return ResponseEntity.ok(meetingService.getMeetings(status));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/meetings
  // Randevu oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Randevu oluştur", description = "Sadece öğretmen randevu oluşturabilir.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<MeetingResponse> createMeeting(
      @Valid @RequestBody MeetingRequest req
  ) {
    log.info("POST /meetings studentId={}", req.getStudentId());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(meetingService.createMeeting(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/meetings/{id}/status
  // Randevu durumunu güncelle — sadece öğretmen
  // "scheduled" → "completed" veya "cancelled"
  // ─────────────────────────────────────────
  @PutMapping("/{id}/status")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(
      summary = "Randevu durumunu güncelle",
      description = "scheduled, completed veya cancelled olarak güncellenebilir."
  )
  public ResponseEntity<MeetingResponse> updateStatus(
      @PathVariable Long id,
      @Valid @RequestBody MeetingStatusRequest req
  ) {
    log.info("PUT /meetings/{}/status status={}", id, req.getStatus());
    return ResponseEntity.ok(meetingService.updateStatus(id, req));
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/meetings/{id}
  // Randevu sil — sadece öğretmen
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Randevu sil", description = "Sadece öğretmen randevu silebilir.")
  public ResponseEntity<Void> deleteMeeting(@PathVariable Long id) {
    log.info("DELETE /meetings/{}", id);
    meetingService.deleteMeeting(id);
    return ResponseEntity.noContent().build();
  }
}