package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.ExamAssignRequest;
import com.education.rehberiz.dto.request.ExamResultRequest;
import com.education.rehberiz.dto.response.ExamResultResponse;
import com.education.rehberiz.entity.ExamResult;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.repository.ExamResultRepository;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamService {

  private final ExamResultRepository examResultRepository;
  private final UserRepository       userRepository;

  // ─────────────────────────────────────────
  // Sınavları getir
  // Öğretmen → herkesi görebilir, filtre yapabilir
  // Öğrenci  → sadece kendini görebilir
  // ─────────────────────────────────────────
  public List<ExamResultResponse> getExams(Long studentId, String type) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Sınavlar getiriliyor: isTeacher={}, studentId={}, type={}",
        isTeacher, studentId, type);

    // Öğrenci sadece kendi sınavlarını görebilir
    if (!isTeacher) {
      studentId = currentUserId;
    }

    List<ExamResult> results;

    if (studentId != null && type != null) {
      // Hem öğrenci hem tür filtresi
      results = examResultRepository.findByStudentIdAndType(studentId, type);
    } else if (studentId != null) {
      // Sadece öğrenci filtresi
      results = examResultRepository.findByStudentId(studentId);
    } else if (type != null) {
      // Sadece tür filtresi
      results = examResultRepository.findAllByType(type);
    } else {
      // Filtre yok — tümü
      results = examResultRepository.findAll();
    }

    return results.stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Sınav sonucu ekle
  // Öğretmen → studentId ile başkası adına ekleyebilir
  // Öğrenci  → sadece kendisi adına ekleyebilir
  // ─────────────────────────────────────────
  public ExamResultResponse addExam(ExamResultRequest req) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    // Hedef öğrenciyi belirle
    Long targetStudentId;
    if (isTeacher && req.getStudentId() != null) {
      // Öğretmen başkası adına ekliyorsa
      targetStudentId = req.getStudentId();
    } else {
      // Öğrenci veya kendi adına ekleyen öğretmen
      targetStudentId = currentUserId;
    }

    log.info("Sınav ekleniyor: studentId={}, examName={}", targetStudentId, req.getExamName());

    // Net hesapla: doğru - (yanlış / 4)
    BigDecimal net = calculateNet(req.getCorrect(), req.getWrong());

    ExamResult exam = ExamResult.builder()
        .studentId(targetStudentId)
        .examName(req.getExamName())
        .date(req.getDate())
        .type(req.getType())
        .correct(req.getCorrect() != null ? req.getCorrect() : 0)
        .wrong(req.getWrong() != null ? req.getWrong() : 0)
        .empty(req.getEmpty() != null ? req.getEmpty() : 0)
        .net(net)
        .build();

    ExamResult saved = examResultRepository.save(exam);
    log.info("Sınav eklendi: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Sınav ata — sadece öğretmen
  // Birden fazla öğrenciye aynı sınavı atar
  // ─────────────────────────────────────────
  public List<ExamResultResponse> assignExam(ExamAssignRequest req) {
    log.info("Sınav atanıyor: {} öğrenciye", req.getStudentIds().size());

    List<ExamResultResponse> responses = new ArrayList<>();

    for (Long sid : req.getStudentIds()) {
      ExamResult exam = ExamResult.builder()
          .studentId(sid)
          .examName(req.getExamName())
          .date(req.getDate())
          .type(req.getType())
          // Başlangıçta sıfır — öğrenci dolduracak
          .correct(0)
          .wrong(0)
          .empty(0)
          .net(BigDecimal.ZERO)
          .build();

      responses.add(toResponse(examResultRepository.save(exam)));
    }

    log.info("Sınav {} öğrenciye atandı", responses.size());
    return responses;
  }

  // ─────────────────────────────────────────
  // Sınav sil
  // Öğretmen → her sınavı silebilir
  // Öğrenci  → sadece kendi sınavını silebilir
  // ─────────────────────────────────────────
  public void deleteExam(Long id) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Sınav siliniyor: id={}", id);

    ExamResult exam = examResultRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Sınav bulunamadı: id=" + id
        ));

    // Öğrenci sadece kendi sınavını silebilir
    if (!isTeacher && !exam.getStudentId().equals(currentUserId)) {
      throw new UnauthorizedException("Bu sınavı silme yetkiniz yok");
    }

    examResultRepository.deleteById(id);
    log.info("Sınav silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // Net hesapla: doğru - (yanlış / 4)
  // Null gelirse 0 kabul edilir
  // ─────────────────────────────────────────
  private BigDecimal calculateNet(Integer correct, Integer wrong) {
    int c = (correct != null) ? correct : 0;
    int w = (wrong != null) ? wrong : 0;
    double net = c - (w / 4.0);
    return BigDecimal.valueOf(net).setScale(2, RoundingMode.HALF_UP);
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private ExamResultResponse toResponse(ExamResult e) {
    String studentName = userRepository.findById(e.getStudentId())
        .map(User::getName)
        .orElse("Bilinmiyor");

    return ExamResultResponse.builder()
        .id(e.getId())
        .studentId(e.getStudentId())
        .studentName(studentName)
        .examName(e.getExamName())
        .date(e.getDate())
        .type(e.getType())
        .correct(e.getCorrect())
        .wrong(e.getWrong())
        .empty(e.getEmpty())
        .net(e.getNet())
        .createdAt(e.getCreatedAt())
        .build();
  }
}