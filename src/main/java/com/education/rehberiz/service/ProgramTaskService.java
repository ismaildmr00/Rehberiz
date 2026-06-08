package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.ProgramTaskRequest;
import com.education.rehberiz.dto.response.ProgramTaskResponse;
import com.education.rehberiz.dto.response.ProgramTaskStudentInfo;
import com.education.rehberiz.entity.ProgramTask;
import com.education.rehberiz.entity.ProgramTaskStudent;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.repository.ProgramTaskRepository;
import com.education.rehberiz.repository.ProgramTaskStudentRepository;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramTaskService {

  private final ProgramTaskRepository        programTaskRepository;
  private final ProgramTaskStudentRepository programTaskStudentRepository;
  private final UserRepository               userRepository;

  // ─────────────────────────────────────────
  // Haftalık görevleri getir
  // Öğretmen → tümünü görebilir
  // Öğrenci  → sadece kendine atananları görebilir
  // ─────────────────────────────────────────
  public List<ProgramTaskResponse> getTasks(LocalDate weekDate) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isTeacher  = SecurityUtils.isTeacher();

    log.info("Program görevleri getiriliyor: isTeacher={}, weekDate={}", isTeacher, weekDate);

    // Hafta filtresine göre görevleri al
    List<ProgramTask> tasks;
    if (weekDate != null) {
      tasks = programTaskRepository.findByWeekDate(weekDate);
    } else {
      tasks = programTaskRepository.findAll();
    }

    // Öğrenci ise sadece kendine atananları göster
    if (!isTeacher) {
      List<Long> myTaskIds = programTaskStudentRepository
          .findByStudentId(currentUserId)
          .stream()
          .map(ProgramTaskStudent::getTaskId)
          .collect(Collectors.toList());

      tasks = tasks.stream()
          .filter(t -> myTaskIds.contains(t.getId()))
          .collect(Collectors.toList());
    }

    final boolean teacherView = isTeacher;
    return tasks.stream()
        .map(t -> buildResponse(t, teacherView ? null : currentUserId))
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Haftalık görev oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @Transactional
  public ProgramTaskResponse createTask(ProgramTaskRequest req) {
    log.info("Program görevi oluşturuluyor: text={}, dayOfWeek={}", req.getText(), req.getDayOfWeek());

    ProgramTask task = ProgramTask.builder()
        .text(req.getText())
        .dayOfWeek(req.getDayOfWeek())
        .weekDate(req.getWeekDate())
        .isExam(req.getIsExam() != null ? req.getIsExam() : false)
        .examType(req.getExamType())
        .build();

    ProgramTask savedTask = programTaskRepository.save(task);

    // Öğrencilere ata
    if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
      for (Long sid : req.getStudentIds()) {
        ProgramTaskStudent link = ProgramTaskStudent.builder()
            .taskId(savedTask.getId())
            .studentId(sid)
            .completed(false)
            .build();
        programTaskStudentRepository.save(link);
      }
    }

    log.info("Program görevi oluşturuldu: id={}", savedTask.getId());
    return buildResponse(savedTask, null);
  }

  // ─────────────────────────────────────────
  // Görevi tamamlandı işaretle — öğrenci
  // ─────────────────────────────────────────
  @Transactional
  public void completeTask(Long taskId) {
    Long studentId = SecurityUtils.getCurrentUserId();
    log.info("Görev tamamlanıyor: taskId={}, studentId={}", taskId, studentId);

    ProgramTaskStudent link = programTaskStudentRepository
        .findByTaskIdAndStudentId(taskId, studentId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Bu görev size atanmamış: id=" + taskId
        ));

    link.setCompleted(true);
    programTaskStudentRepository.save(link);

    log.info("Görev tamamlandı: taskId={}, studentId={}", taskId, studentId);
  }

  // ─────────────────────────────────────────
  // Görev sil — sadece öğretmen
  // ─────────────────────────────────────────
  @Transactional
  public void deleteTask(Long id) {
    log.info("Görev siliniyor: id={}", id);

    programTaskRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Görev bulunamadı: id=" + id
        ));

    programTaskRepository.deleteById(id);
    log.info("Görev silindi: id={}", id);
  }

  // ─────────────────────────────────────────
  // ProgramTask → Response dönüştürücü
  // filterStudentId verilirse sadece o öğrencinin durumu gelir
  // null verilirse tüm öğrencilerin durumu gelir
  // ─────────────────────────────────────────
  private ProgramTaskResponse buildResponse(ProgramTask t, Long filterStudentId) {
    List<ProgramTaskStudent> links = programTaskStudentRepository
        .findByTaskId(t.getId());

    List<ProgramTaskStudentInfo> studentInfos = links.stream()
        .filter(link -> filterStudentId == null ||
            link.getStudentId().equals(filterStudentId))
        .map(link -> {
          String name = userRepository.findById(link.getStudentId())
              .map(User::getName)
              .orElse("Bilinmiyor");
          return ProgramTaskStudentInfo.builder()
              .studentId(link.getStudentId())
              .studentName(name)
              .completed(link.getCompleted())
              .build();
        })
        .collect(Collectors.toList());

    return ProgramTaskResponse.builder()
        .id(t.getId())
        .text(t.getText())
        .dayOfWeek(t.getDayOfWeek())
        .weekDate(t.getWeekDate())
        .isExam(t.getIsExam())
        .examType(t.getExamType())
        .students(studentInfos)
        .build();
  }
}