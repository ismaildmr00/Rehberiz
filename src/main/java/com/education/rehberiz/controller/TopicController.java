package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.TopicProgressRequest;
import com.education.rehberiz.dto.request.TopicRequest;
import com.education.rehberiz.dto.response.TopicResponse;
import com.education.rehberiz.service.TopicService;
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
@RequestMapping("/api/v1/topics")
@RequiredArgsConstructor
@Tag(name = "3. Topics", description = "TYT/AYT konu yönetimi")
public class TopicController {

  private final TopicService topicService;

  // ─────────────────────────────────────────
  // GET /api/v1/topics?examType=TYT
  // Konuları listele
  // Öğrenci → tamamladıkları işaretli gelir
  // Öğretmen → completed null gelir
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Konuları listele",
      description = "examType=TYT veya AYT filtresi opsiyonel. Öğrenci için tamamlandı bilgisi gelir."
  )
  public ResponseEntity<List<TopicResponse>> getTopics(
      @RequestParam(required = false) String examType
  ) {
    log.info("GET /topics examType={}", examType);
    return ResponseEntity.ok(topicService.getTopics(examType));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/topics
  // Yeni konu ekle — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Konu ekle", description = "Sadece öğretmen yeni konu ekleyebilir.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<TopicResponse> createTopic(@Valid @RequestBody TopicRequest req) {
    log.info("POST /topics name={}", req.getName());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(topicService.createTopic(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/topics/{id}/progress
  // Konu ilerleme güncelle
  // Öğretmen → herhangi öğrenci için
  // Öğrenci  → sadece kendisi için
  // ─────────────────────────────────────────
  @PutMapping("/{id}/progress")
  @Operation(
      summary = "Konu ilerleme güncelle",
      description = "Öğrenci sadece kendi ilerlemesini güncelleyebilir."
  )
  public ResponseEntity<Void> updateProgress(
      @PathVariable Long id,
      @Valid @RequestBody TopicProgressRequest req
  ) {
    log.info("PUT /topics/{}/progress studentId={}", id, req.getStudentId());
    topicService.updateProgress(id, req);
    return ResponseEntity.ok().build();
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/topics/{id}
  // Konu sil — sadece öğretmen
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Konu sil", description = "Sadece öğretmen konu silebilir.")
  public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
    log.info("DELETE /topics/{}", id);
    topicService.deleteTopic(id);
    return ResponseEntity.noContent().build();
  }
}