package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.AssignmentRequest;
import com.education.rehberiz.dto.request.MissingCountRequest;
import com.education.rehberiz.dto.request.PhotoSubmissionRequest;
import com.education.rehberiz.dto.response.AssignmentResponse;
import com.education.rehberiz.dto.response.AssignmentStudentInfo;
import com.education.rehberiz.entity.*;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.repository.*;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentService {

  private final AssignmentRepository            assignmentRepository;
  private final AssignmentStudentRepository     assignmentStudentRepository;
  private final AssignmentMissingCountRepository missingCountRepository;
  private final AssignmentPhotoSubmissionRepository photoSubmissionRepository;
  private final UserRepository                  userRepository;

  // ─────────────────────────────────────────
  // Ödevleri getir
  // Öğretmen → studentId verirse o öğrencinin ödevleri
  //             vermezse tüm ödevler
  // Öğrenci  → sadece kendi ödevleri
  // ─────────────────────────────────────────
  public List<AssignmentResponse> getAssignments(Long studentId) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Ödevler getiriliyor: isTeacher={}, studentId={}", isTeacher, studentId);

    // Öğrenci ise sadece kendi ödevlerini görebilir
    if (!isTeacher) {
      studentId = currentUserId;
    }

    if (studentId != null) {
      // Belirli öğrencinin ödevlerini getir
      final Long finalStudentId = studentId;
      List<Long> assignmentIds = assignmentStudentRepository
          .findAssignmentIdsByStudentId(finalStudentId);

      return assignmentIds.stream()
          .map(aId -> assignmentRepository.findById(aId)
              .orElseThrow(() -> new ResourceNotFoundException(
                  "Ödev bulunamadı: id=" + aId)))
          .map(a -> buildResponse(a, finalStudentId))
          .collect(Collectors.toList());
    }

    // Öğretmen tüm ödevleri istiyor
    return assignmentRepository.findAll()
        .stream()
        .map(a -> buildResponse(a, null))
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Yeni ödev oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @Transactional
  public AssignmentResponse createAssignment(AssignmentRequest req) {
    log.info("Ödev oluşturuluyor: title={}", req.getTitle());

    // Ödevi kaydet
    Assignment assignment = Assignment.builder()
        .title(req.getTitle())
        .description(req.getDescription())
        .dueDate(req.getDueDate())
        .fromProgram(req.getFromProgram() != null ? req.getFromProgram() : false)
        .dayOfWeek(req.getDayOfWeek())
        .examAssignment(req.getExamAssignment() != null ? req.getExamAssignment() : false)
        .examType(req.getExamType())
        .build();

    Assignment savedAssignment = assignmentRepository.save(assignment);

    // Öğrencilere ata
    if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
      for (Long sid : req.getStudentIds()) {
        AssignmentStudent link = AssignmentStudent.builder()
            .assignmentId(savedAssignment.getId())
            .studentId(sid)
            .completed(false)
            .build();
        assignmentStudentRepository.save(link);
      }
    }

    log.info("Ödev oluşturuldu: id={}", savedAssignment.getId());
    return buildResponse(savedAssignment, null);
  }

  // ─────────────────────────────────────────
  // Ödevi tamamlandı işaretle — öğrenci
  // ─────────────────────────────────────────
  @Transactional
  public void completeAssignment(Long assignmentId) {
    Long studentId = SecurityUtils.getCurrentUserId();
    log.info("Ödev tamamlanıyor: assignmentId={}, studentId={}", assignmentId, studentId);

    AssignmentStudent link = assignmentStudentRepository
        .findByAssignmentIdAndStudentId(assignmentId, studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Bu ödev size atanmamış: id=" + assignmentId
        ));

    link.setCompleted(true);
    assignmentStudentRepository.save(link);
    log.info("Ödev tamamlandı: assignmentId={}, studentId={}", assignmentId, studentId);
  }

  // ─────────────────────────────────────────
  // Eksik sayısı ekle — öğrenci
  // ─────────────────────────────────────────
  public void addMissingCount(Long assignmentId, MissingCountRequest req) {
    Long studentId = SecurityUtils.getCurrentUserId();
    log.info("Eksik ekleniyor: assignmentId={}, studentId={}, count={}",
        assignmentId, studentId, req.getCount());

    // Ödev var mı?
    assignmentRepository.findById(assignmentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Ödev bulunamadı: id=" + assignmentId
        ));

    AssignmentMissingCount missing = AssignmentMissingCount.builder()
        .assignmentId(assignmentId)
        .studentId(studentId)
        .missingCount(req.getCount())
        .build();

    missingCountRepository.save(missing);
    log.info("Eksik eklendi: id={}", missing.getId());
  }

  // ─────────────────────────────────────────
  // Fotoğraf gönder — öğrenci
  // ─────────────────────────────────────────
  public void addPhotoSubmission(Long assignmentId, PhotoSubmissionRequest req) {
    Long studentId = SecurityUtils.getCurrentUserId();
    log.info("Fotoğraf gönderiliyor: assignmentId={}, studentId={}", assignmentId, studentId);

    // Ödev var mı?
    assignmentRepository.findById(assignmentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Ödev bulunamadı: id=" + assignmentId
        ));

    AssignmentPhotoSubmission photo = AssignmentPhotoSubmission.builder()
        .assignmentId(assignmentId)
        .studentId(studentId)
        .photoUrl(req.getPhotoUrl())
        .submittedAt(LocalDateTime.now())
        .build();

    photoSubmissionRepository.save(photo);
    log.info("Fotoğraf gönderildi: id={}", photo.getId());
  }

  // ─────────────────────────────────────────
  // Ödev sil — sadece öğretmen
  // ─────────────────────────────────────────
  @Transactional
  public void deleteAssignment(Long id) {
    log.info("Ödev siliniyor: id={}", id);

    assignmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Ödev bulunamadı: id=" + id
        ));

    assignmentRepository.deleteById(id);
    log.info("Ödev silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // Ödev → Response dönüştürücü
  // filterStudentId verildiyse sadece o öğrencinin durumu gelir
  // null verilirse tüm öğrencilerin durumu gelir
  // ─────────────────────────────────────────
  private AssignmentResponse buildResponse(Assignment a, Long filterStudentId) {
    List<AssignmentStudent> links = assignmentStudentRepository
        .findByAssignmentId(a.getId());

    List<AssignmentStudentInfo> studentInfos = links.stream()
        .filter(link -> filterStudentId == null ||
            link.getStudentId().equals(filterStudentId))
        .map(link -> {
          String name = userRepository.findById(link.getStudentId())
              .map(User::getName)
              .orElse("Bilinmiyor");
          return AssignmentStudentInfo.builder()
              .studentId(link.getStudentId())
              .studentName(name)
              .completed(link.getCompleted())
              .build();
        })
        .collect(Collectors.toList());

    return AssignmentResponse.builder()
        .id(a.getId())
        .title(a.getTitle())
        .description(a.getDescription())
        .dueDate(a.getDueDate())
        .fromProgram(a.getFromProgram())
        .dayOfWeek(a.getDayOfWeek())
        .examAssignment(a.getExamAssignment())
        .examType(a.getExamType())
        .createdAt(a.getCreatedAt())
        .students(studentInfos)
        .build();
  }
}