package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.TopicProgressRequest;
import com.education.rehberiz.dto.request.TopicRequest;
import com.education.rehberiz.dto.response.TopicResponse;
import com.education.rehberiz.entity.StudentTopicProgress;
import com.education.rehberiz.entity.Topic;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.repository.StudentTopicProgressRepository;
import com.education.rehberiz.repository.TopicRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicService {

  private final TopicRepository topicRepository;
  private final StudentTopicProgressRepository progressRepository;

  // ─────────────────────────────────────────
  // Konuları getir
  // Öğrenci → tamamladığı konular işaretli gelir
  // Öğretmen → completed alanı null gelir
  // ─────────────────────────────────────────
  public List<TopicResponse> getTopics(String examType) {
    log.info("Konular getiriliyor: examType={}", examType);

    Long currentUserId = SecurityUtils.getCurrentUserId();
    boolean isStudent  = SecurityUtils.isStudent();

    // Konuları getir
    List<Topic> topics;
    if (examType != null && !examType.isBlank()) {
      topics = topicRepository.findByExamTypeOrderByOrderIndexAsc(examType);
    } else {
      topics = topicRepository.findAllByOrderByOrderIndexAsc();
    }

    // Öğrenci ise kendi ilerleme haritasını hazırla
    // topicId → completed şeklinde map oluşturuyoruz
    Map<Long, Boolean> progressMap = Map.of();
    if (isStudent) {
      progressMap = progressRepository
          .findByStudentId(currentUserId)
          .stream()
          .collect(Collectors.toMap(
              StudentTopicProgress::getTopicId,
              StudentTopicProgress::getCompleted
          ));
    }

    // final yapıyoruz çünkü lambda içinde kullanacağız
    final Map<Long, Boolean> finalProgressMap = progressMap;

    return topics.stream()
        .map(topic -> TopicResponse.builder()
            .id(topic.getId())
            .name(topic.getName())
            .subject(topic.getSubject())
            .examType(topic.getExamType())
            .orderIndex(topic.getOrderIndex())
            // Öğrenci ise ilerleme bilgisini ekle, yoksa null
            .completed(isStudent
                ? finalProgressMap.getOrDefault(topic.getId(), false)
                : null)
            .build())
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Yeni konu ekle — sadece öğretmen
  // ─────────────────────────────────────────
  public TopicResponse createTopic(TopicRequest req) {
    log.info("Konu oluşturuluyor: name={}, examType={}", req.getName(), req.getExamType());

    Topic topic = Topic.builder()
        .name(req.getName())
        .subject(req.getSubject())
        .examType(req.getExamType())
        .orderIndex(req.getOrderIndex())
        .build();

    Topic savedTopic = topicRepository.save(topic);
    log.info("Konu oluşturuldu: id={}", savedTopic.getId());

    return TopicResponse.builder()
        .id(savedTopic.getId())
        .name(savedTopic.getName())
        .subject(savedTopic.getSubject())
        .examType(savedTopic.getExamType())
        .orderIndex(savedTopic.getOrderIndex())
        .completed(null)
        .build();
  }

  // ─────────────────────────────────────────
  // Konu ilerleme güncelle
  // Öğretmen → herhangi bir öğrenci için
  // Öğrenci  → sadece kendisi için
  // ─────────────────────────────────────────
  public void updateProgress(Long topicId, TopicProgressRequest req) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Konu ilerleme güncelleniyor: topicId={}, studentId={}", topicId, req.getStudentId());

    // Öğrenci başkasının ilerlemesini değiştirmeye çalışıyor mu?
    if (SecurityUtils.isStudent() && !currentUserId.equals(req.getStudentId())) {
      throw new UnauthorizedException(
          "Sadece kendi konu ilerlemenizi güncelleyebilirsiniz"
      );
    }

    // Konu var mı?
    topicRepository.findById(topicId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Konu bulunamadı: id=" + topicId
        ));

    // Kayıt varsa güncelle, yoksa yeni oluştur
    StudentTopicProgress progress = progressRepository
        .findByStudentIdAndTopicId(req.getStudentId(), topicId)
        .orElseGet(() -> StudentTopicProgress.builder()
            .studentId(req.getStudentId())
            .topicId(topicId)
            .build());

    progress.setCompleted(req.getCompleted());
    progressRepository.save(progress);

    log.info("Konu ilerleme güncellendi: topicId={}, studentId={}, completed={}",
        topicId, req.getStudentId(), req.getCompleted());
  }

  // ─────────────────────────────────────────
  // Konu sil — sadece öğretmen
  // ─────────────────────────────────────────
  public void deleteTopic(Long id) {
    log.info("Konu siliniyor: id={}", id);

    topicRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Konu bulunamadı: id=" + id
        ));

    topicRepository.deleteById(id);
    log.info("Konu silindi: id={}", id);
  }
}