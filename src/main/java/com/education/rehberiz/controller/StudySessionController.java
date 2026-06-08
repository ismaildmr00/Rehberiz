package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.StudySessionRequest;
import com.education.rehberiz.dto.response.StudySessionResponse;
import com.education.rehberiz.service.StudySessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/study-sessions")
@RequiredArgsConstructor
@Tag(name = "6. Study Sessions", description = "Çalışma oturumu yönetimi")
public class StudySessionController {

  private final StudySessionService studySessionService;

  // ─────────────────────────────────────────
  // GET /api/v1/study-sessions?studentId=2
  // Çalışma oturumlarını listele
  // Öğretmen → studentId verirse o öğrencinin, vermezse tümü
  // Öğrenci  → sadece kendi oturumları
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Çalışma oturumlarını listele",
      description = "Öğretmen studentId ile filtreleyebilir. Öğrenci sadece kendini görebilir."
  )
  public ResponseEntity<List<StudySessionResponse>> getSessions(
      @RequestParam(required = false) Long studentId
  ) {
    log.info("GET /study-sessions studentId={}", studentId);
    return ResponseEntity.ok(studySessionService.getSessions(studentId));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/study-sessions
  // Çalışma oturumu ekle
  // Token'dan öğrenci belirlenir, studentId gönderilmez
  // ─────────────────────────────────────────
  @PostMapping
  @Operation(
      summary = "Çalışma oturumu ekle",
      description = "Token'dan öğrenci belirlenir. durationSec saniye cinsindendir."
  )
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<StudySessionResponse> createSession(
      @Valid @RequestBody StudySessionRequest req
  ) {
    log.info("POST /study-sessions subject={}", req.getSubject());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(studySessionService.createSession(req));
  }
}