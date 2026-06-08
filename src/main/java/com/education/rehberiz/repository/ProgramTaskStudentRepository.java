package com.education.rehberiz.repository;

import com.education.rehberiz.entity.ProgramTaskStudent;
import com.education.rehberiz.entity.ProgramTaskStudentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgramTaskStudentRepository
    extends JpaRepository<ProgramTaskStudent, ProgramTaskStudentId> {

  // Öğrencinin tüm görev atamalarını getir
  List<ProgramTaskStudent> findByStudentId(Long studentId);

  // Belirli bir görevin tüm öğrenci atamalarını getir
  List<ProgramTaskStudent> findByTaskId(Long taskId);

  // Belirli görev + belirli öğrenci kaydını getir
  Optional<ProgramTaskStudent> findByTaskIdAndStudentId(
      Long taskId,
      Long studentId
  );

  // Birden fazla görevin öğrenci atamalarını tek sorguda getir
  // ProgramTask listesi için verimli sorgu
  List<ProgramTaskStudent> findByTaskIdIn(List<Long> taskIds);
}