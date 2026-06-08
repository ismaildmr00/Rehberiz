package com.education.rehberiz.repository;

import com.education.rehberiz.entity.StudentTopicProgress;
import com.education.rehberiz.entity.StudentTopicProgressId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentTopicProgressRepository
    extends JpaRepository<StudentTopicProgress, StudentTopicProgressId> {

  // Öğrencinin tüm konu ilerlemelerini getir
  List<StudentTopicProgress> findByStudentId(Long studentId);

  // Belirli öğrenci + belirli konu için ilerleme kaydı var mı?
  Optional<StudentTopicProgress> findByStudentIdAndTopicId(Long studentId, Long topicId);
}