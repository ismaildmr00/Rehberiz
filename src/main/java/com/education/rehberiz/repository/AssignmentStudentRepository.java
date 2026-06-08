package com.education.rehberiz.repository;

import com.education.rehberiz.entity.AssignmentStudent;
import com.education.rehberiz.entity.AssignmentStudentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentStudentRepository
    extends JpaRepository<AssignmentStudent, AssignmentStudentId> {

  // Bir öğrencinin tüm ödev atamalarını getir
  List<AssignmentStudent> findByStudentId(Long studentId);

  // Bir ödevin tüm öğrenci atamalarını getir
  List<AssignmentStudent> findByAssignmentId(Long assignmentId);

  // Belirli ödev + belirli öğrenci kaydını getir
  Optional<AssignmentStudent> findByAssignmentIdAndStudentId(
      Long assignmentId,
      Long studentId
  );

  // Öğrenciye atanmış tüm ödev ID'lerini getir
  // NOT: alias olarak "a" kullanıyoruz — "as" SQL reserved keyword'ü!
  @Query("SELECT a.assignmentId FROM AssignmentStudent a WHERE a.studentId = :studentId")
  List<Long> findAssignmentIdsByStudentId(@Param("studentId") Long studentId);
}