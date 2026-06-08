package com.education.rehberiz.repository;

import com.education.rehberiz.entity.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

  // Öğrencinin tüm sınav sonuçlarını getir
  List<ExamResult> findByStudentId(Long studentId);

  // Öğrencinin belirli türdeki (TYT/AYT) sınav sonuçlarını getir
  List<ExamResult> findByStudentIdAndType(Long studentId, String type);

  // Tüm öğrencilerin belirli türdeki sınavlarını getir (öğretmen için)
  List<ExamResult> findAllByType(String type);

  // Öğrencinin sınavlarını tarihe göre sıralı getir
  List<ExamResult> findByStudentIdOrderByDateAsc(Long studentId);
}