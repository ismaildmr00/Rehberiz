package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.ProgramTaskRequest;
import com.education.rehberiz.dto.response.ProgramTaskResponse;
import com.education.rehberiz.service.ProgramTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/program-tasks")
@RequiredArgsConstructor
@Tag(name = "11. Program Tasks", description = "Haftalık program görevleri")
public class ProgramTaskController {

  private final ProgramTaskService programTaskService;

  // ─────────────────────────────────────────
  // GET /api/v1/program-tasks?weekDate=2026-05-19
  // Haftalık görevleri listele
  // Öğretmen → tümünü
  // Öğrenci  → sadece kendine atananları
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Haftalık görevleri listele",
      description = "weekDate=YYYY-MM-DD formatında opsiyonel. Öğrenci sadece kendine atananları görür."
  )
  public ResponseEntity<List<ProgramTaskResponse>> getTasks(
      @RequestParam(required = false)
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekDate
  ) {
    log.info("GET /program-tasks weekDate={}", weekDate);
    return ResponseEntity.ok(programTaskService.getTasks(weekDate));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/program-tasks
  // Yeni görev oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(
      summary = "Görev oluştur",
      description = "Sadece öğretmen görev oluşturabilir. studentIds ile öğrencilere atanır."
  )
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<ProgramTaskResponse> createTask(
      @Valid @RequestBody ProgramTaskRequest req
  ) {
    log.info("POST /program-tasks dayOfWeek={}", req.getDayOfWeek());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(programTaskService.createTask(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/program-tasks/{id}/complete
  // Görevi tamamlandı işaretle — sadece öğrenci
  // ─────────────────────────────────────────
  @PutMapping("/{id}/complete")
  @PreAuthorize("hasRole('STUDENT')")
  @Operation(
      summary = "Görevi tamamla",
      description = "Öğrenci görevi tamamlandı olarak işaretler."
  )
  public ResponseEntity<Void> completeTask(@PathVariable Long id) {
    log.info("PUT /program-tasks/{}/complete", id);
    programTaskService.completeTask(id);
    return ResponseEntity.ok().build();
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/program-tasks/{id}
  // Görev sil — sadece öğretmen
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Görev sil", description = "Sadece öğretmen görev silebilir.")
  public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
    log.info("DELETE /program-tasks/{}", id);
    programTaskService.deleteTask(id);
    return ResponseEntity.noContent().build();
  }
}