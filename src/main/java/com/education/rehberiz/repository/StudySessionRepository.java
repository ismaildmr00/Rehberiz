package com.education.rehberiz.repository;

import com.education.rehberiz.entity.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

  // Öğrencinin tüm çalışma oturumlarını getir
  List<StudySession> findByStudentId(Long studentId);

  // Öğrencinin belirli tarihteki çalışma oturumlarını getir
  List<StudySession> findByStudentIdAndDate(Long studentId, LocalDate date);

  // Öğrencinin belirli dersteki oturumlarını getir
  List<StudySession> findByStudentIdAndSubject(Long studentId, String subject);
}