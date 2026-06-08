package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.MeetingRequest;
import com.education.rehberiz.dto.request.MeetingStatusRequest;
import com.education.rehberiz.dto.response.MeetingResponse;
import com.education.rehberiz.entity.Meeting;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.repository.MeetingRepository;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MeetingService {

  private final MeetingRepository meetingRepository;
  private final UserRepository    userRepository;

  // ─────────────────────────────────────────
  // Randevuları getir
  // Öğretmen → tümünü görebilir, status filtresi yapabilir
  // Öğrenci  → sadece kendi randevuları
  // ─────────────────────────────────────────
  public List<MeetingResponse> getMeetings(String status) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Randevular getiriliyor: isTeacher={}, status={}", isTeacher, status);

    List<Meeting> meetings;

    if (isTeacher) {
      meetings = (status != null)
          ? meetingRepository.findByStatus(status)
          : meetingRepository.findAll();
    } else {
      meetings = (status != null)
          ? meetingRepository.findByStudentIdAndStatus(currentUserId, status)
          : meetingRepository.findByStudentId(currentUserId);
    }

    return meetings.stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Randevu oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  public MeetingResponse createMeeting(MeetingRequest req) {
    log.info("Randevu oluşturuluyor: studentId={}, title={}", req.getStudentId(), req.getTitle());

    // Öğrenci var mı?
    userRepository.findById(req.getStudentId())
        .orElseThrow(() -> new ResourceNotFoundException(
            "Öğrenci bulunamadı: id=" + req.getStudentId()
        ));

    Meeting meeting = Meeting.builder()
        .studentId(req.getStudentId())
        .title(req.getTitle())
        .date(req.getDate())
        .time(req.getTime())
        .durationMin(req.getDurationMin())
        .status(req.getStatus())
        .type(req.getType())
        .link(req.getLink())
        .notes(req.getNotes())
        .build();

    Meeting saved = meetingRepository.save(meeting);
    log.info("Randevu oluşturuldu: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Randevu durumunu güncelle — sadece öğretmen
  // ─────────────────────────────────────────
  public MeetingResponse updateStatus(Long id, MeetingStatusRequest req) {
    log.info("Randevu durumu güncelleniyor: id={}, status={}", id, req.getStatus());

    Meeting meeting = meetingRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Randevu bulunamadı: id=" + id
        ));

    meeting.setStatus(req.getStatus());
    Meeting saved = meetingRepository.save(meeting);

    log.info("Randevu durumu güncellendi: id={}", id);
    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Randevu sil — sadece öğretmen
  // ─────────────────────────────────────────
  public void deleteMeeting(Long id) {
    log.info("Randevu siliniyor: id={}", id);

    meetingRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Randevu bulunamadı: id=" + id
        ));

    meetingRepository.deleteById(id);
    log.info("Randevu silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private MeetingResponse toResponse(Meeting m) {
    String studentName = userRepository.findById(m.getStudentId())
        .map(User::getName)
        .orElse("Bilinmiyor");

    return MeetingResponse.builder()
        .id(m.getId())
        .studentId(m.getStudentId())
        .studentName(studentName)
        .title(m.getTitle())
        .date(m.getDate())
        .time(m.getTime())
        .durationMin(m.getDurationMin())
        .status(m.getStatus())
        .type(m.getType())
        .link(m.getLink())
        .notes(m.getNotes())
        .createdAt(m.getCreatedAt())
        .build();
  }
}