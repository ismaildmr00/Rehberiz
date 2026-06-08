package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.StudySessionRequest;
import com.education.rehberiz.dto.response.StudySessionResponse;
import com.education.rehberiz.entity.StudySession;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.repository.StudySessionRepository;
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
public class StudySessionService {

  private final StudySessionRepository studySessionRepository;
  private final UserRepository         userRepository;

  // ─────────────────────────────────────────
  // Çalışma oturumlarını getir
  // Öğretmen → studentId verirse o öğrencinin, vermezse tümü
  // Öğrenci  → sadece kendi oturumları
  // ─────────────────────────────────────────
  public List<StudySessionResponse> getSessions(Long studentId) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Çalışma oturumları getiriliyor: isTeacher={}, studentId={}",
        isTeacher, studentId);

    List<StudySession> sessions;

    if (!isTeacher) {
      // Öğrenci sadece kendini görebilir
      sessions = studySessionRepository.findByStudentId(currentUserId);
    } else if (studentId != null) {
      // Öğretmen belirli öğrencinin oturumlarını istiyor
      sessions = studySessionRepository.findByStudentId(studentId);
    } else {
      // Öğretmen tüm oturumları istiyor
      sessions = studySessionRepository.findAll();
    }

    return sessions.stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Çalışma oturumu ekle — öğrenci
  // ─────────────────────────────────────────
  public StudySessionResponse createSession(StudySessionRequest req) {
    Long studentId = SecurityUtils.getCurrentUserId();
    log.info("Çalışma oturumu ekleniyor: studentId={}, subject={}", studentId, req.getSubject());

    StudySession session = StudySession.builder()
        .studentId(studentId)
        .subject(req.getSubject())
        .examType(req.getExamType())
        .branchSubject(req.getBranchSubject())
        .durationSec(req.getDurationSec())
        .date(req.getDate())
        .build();

    StudySession saved = studySessionRepository.save(session);
    log.info("Çalışma oturumu eklendi: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private StudySessionResponse toResponse(StudySession s) {
    String studentName = userRepository.findById(s.getStudentId())
        .map(User::getName)
        .orElse("Bilinmiyor");

    return StudySessionResponse.builder()
        .id(s.getId())
        .studentId(s.getStudentId())
        .studentName(studentName)
        .subject(s.getSubject())
        .examType(s.getExamType())
        .branchSubject(s.getBranchSubject())
        .durationSec(s.getDurationSec())
        .date(s.getDate())
        .createdAt(s.getCreatedAt())
        .build();
  }
}