package com.education.rehberiz.repository;

import com.education.rehberiz.entity.AssignmentMissingCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentMissingCountRepository
    extends JpaRepository<AssignmentMissingCount, Long> {

  // Belirli ödev + belirli öğrenci için eksik kayıtlarını getir
  List<AssignmentMissingCount> findByAssignmentIdAndStudentId(
      Long assignmentId,
      Long studentId
  );
}