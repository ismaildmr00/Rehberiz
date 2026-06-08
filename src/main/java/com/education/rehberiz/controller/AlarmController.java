package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.AlarmRequest;
import com.education.rehberiz.dto.response.AlarmResponse;
import com.education.rehberiz.service.AlarmService;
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
@RequestMapping("/api/v1/alarms")
@RequiredArgsConstructor
@Tag(name = "9. Alarms", description = "Alarm yönetimi")
public class AlarmController {

  private final AlarmService alarmService;

  // ─────────────────────────────────────────
  // GET /api/v1/alarms
  // Kullanıcının kendi alarmlarını getir
  // ─────────────────────────────────────────
  @GetMapping
  @Operation(
      summary = "Alarmları listele",
      description = "Token'dan belirlenen kullanıcının alarmları listelenir."
  )
  public ResponseEntity<List<AlarmResponse>> getAlarms() {
    log.info("GET /alarms");
    return ResponseEntity.ok(alarmService.getAlarms());
  }

  // ─────────────────────────────────────────
  // POST /api/v1/alarms
  // Yeni alarm oluştur
  // ─────────────────────────────────────────
  @PostMapping
  @Operation(summary = "Alarm oluştur", description = "Başlık, zaman ve tür ile alarm oluşturulur.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<AlarmResponse> createAlarm(
      @Valid @RequestBody AlarmRequest req
  ) {
    log.info("POST /alarms title={}", req.getTitle());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(alarmService.createAlarm(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/alarms/{id}/toggle
  // Alarm aktif/pasif yap
  // ─────────────────────────────────────────
  @PutMapping("/{id}/toggle")
  @Operation(
      summary = "Alarm aktif/pasif yap",
      description = "Aktifse pasif, pasifse aktif yapar."
  )
  public ResponseEntity<AlarmResponse> toggleAlarm(@PathVariable Long id) {
    log.info("PUT /alarms/{}/toggle", id);
    return ResponseEntity.ok(alarmService.toggleAlarm(id));
  }

  // ─────────────────────────────────────────
  // DELETE /api/v1/alarms/{id}
  // Alarm sil
  // ─────────────────────────────────────────
  @DeleteMapping("/{id}")
  @Operation(summary = "Alarm sil", description = "Sadece kendi alarmını silebilirsin.")
  public ResponseEntity<Void> deleteAlarm(@PathVariable Long id) {
    log.info("DELETE /alarms/{}", id);
    alarmService.deleteAlarm(id);
    return ResponseEntity.noContent().build();
  }
}