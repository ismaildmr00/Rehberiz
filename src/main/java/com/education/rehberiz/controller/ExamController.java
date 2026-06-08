package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.ExamAssignRequest;
import com.education.rehberiz.dto.request.ExamResultRequest;
import com.education.rehberiz.dto.response.ExamResultResponse;
import com.education.rehberiz.service.ExamService;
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
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
@Tag(name = "5. Exams", description = "Sınav sonuçları yönetimi")
public class ExamController {

  private final ExamService examService;

  // ─────────────────────────────────────────
  // GET /api/v1/exams?studentId=2&type=TYT
  // Sınavları listele
  // Her iki filtre de opsiyonel
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Sınavları listele",
      description = "studentId ve type filtreleri opsiyonel. Öğrenci sadece kendini görebilir."
  )
  public ResponseEntity<List<ExamResultResponse>> getExams(
      @RequestParam(required = false) Long studentId,
      @RequestParam(required = false) String type
  ) {
    log.info("GET /exams studentId={}, type={}", studentId, type);
    return ResponseEntity.ok(examService.getExams(studentId, type));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/exams
  // Sınav sonucu ekle
  // Öğretmen → studentId ile başkası adına ekleyebilir
  // Öğrenci  → sadece kendi adına ekleyebilir
  // ─────────────────────────────────────────
  @PostMapping
  @Operation(
      summary = "Sınav sonucu ekle",
      description = "Öğretmen başkası adına, öğrenci kendi adına ekleyebilir."
  )
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<ExamResultResponse> addExam(
      @Valid @RequestBody ExamResultRequest req
  ) {
    log.info("POST /exams examName={}", req.getExamName());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(examService.addExam(req));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/exams/assign
  // Sınav ata — sadece öğretmen
  // Birden fazla öğrenciye aynı sınavı atar
  // ─────────────────────────────────────────
  @PostMapping("/assign")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(
      summary = "Sınav ata",
      description = "Öğretmen birden fazla öğrenciye sınav atayabilir."
  )
  public ResponseEntity<List<ExamResultResponse>> assignExam(
      @Valid @RequestBody ExamAssignRequest req
  ) {
    log.info("POST /exams/assign öğrenci sayısı={}", req.getStudentIds().size());
    return ResponseEntity.ok(examService.assignExam(req));
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/exams/{id}
  // Sınav sil
  // Öğretmen → her sınavı silebilir
  // Öğrenci  → sadece kendi sınavını silebilir
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @Operation(
      summary = "Sınav sil",
      description = "Öğretmen her sınavı, öğrenci sadece kendi sınavını silebilir."
  )
  public ResponseEntity<Void> deleteExam(@PathVariable Long id) {
    log.info("DELETE /exams/{}", id);
    examService.deleteExam(id);
    return ResponseEntity.noContent().build();
  }
}