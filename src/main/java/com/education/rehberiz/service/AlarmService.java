package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.AlarmRequest;
import com.education.rehberiz.dto.response.AlarmResponse;
import com.education.rehberiz.entity.Alarm;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.repository.AlarmRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlarmService {

  private final AlarmRepository alarmRepository;

  // ─────────────────────────────────────────
  // Kullanıcının alarmlarını getir
  // Herkes sadece kendi alarmlarını görebilir
  // ─────────────────────────────────────────
  public List<AlarmResponse> getAlarms() {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Alarmlar getiriliyor: userId={}", currentUserId);

    return alarmRepository.findByUserId(currentUserId)
        .stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Alarm oluştur
  // ─────────────────────────────────────────
  public AlarmResponse createAlarm(AlarmRequest req) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Alarm oluşturuluyor: userId={}, title={}", currentUserId, req.getTitle());

    Alarm alarm = Alarm.builder()
        .userId(currentUserId)
        .title(req.getTitle())
        .datetime(req.getDatetime())
        .type(req.getType())
        .active(true)
        .build();

    Alarm saved = alarmRepository.save(alarm);
    log.info("Alarm oluşturuldu: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Alarm aktif/pasif yap
  // ─────────────────────────────────────────
  public AlarmResponse toggleAlarm(Long id) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Alarm toggle ediliyor: id={}, userId={}", id, currentUserId);

    Alarm alarm = alarmRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Alarm bulunamadı: id=" + id
        ));

    // Başkasının alarmını değiştirmeye çalışıyor mu?
    if (!alarm.getUserId().equals(currentUserId)) {
      throw new UnauthorizedException("Bu alarma erişim yetkiniz yok");
    }

    // Aktifse pasif yap, pasifse aktif yap
    alarm.setActive(!alarm.getActive());
    Alarm saved = alarmRepository.save(alarm);

    log.info("Alarm toggle edildi: id={}, active={}", id, saved.getActive());
    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Alarm sil
  // ─────────────────────────────────────────
  public void deleteAlarm(Long id) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Alarm siliniyor: id={}", id);

    Alarm alarm = alarmRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Alarm bulunamadı: id=" + id
        ));

    // Başkasının alarmını silmeye çalışıyor mu?
    if (!alarm.getUserId().equals(currentUserId)) {
      throw new UnauthorizedException("Bu alarma erişim yetkiniz yok");
    }

    alarmRepository.deleteById(id);
    log.info("Alarm silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private AlarmResponse toResponse(Alarm a) {
    return AlarmResponse.builder()
        .id(a.getId())
        .userId(a.getUserId())
        .title(a.getTitle())
        .datetime(a.getDatetime())
        .type(a.getType())
        .active(a.getActive())
        .createdAt(a.getCreatedAt())
        .build();
  }
}