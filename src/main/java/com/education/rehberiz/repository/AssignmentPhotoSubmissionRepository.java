package com.education.rehberiz.repository;

import com.education.rehberiz.entity.AssignmentPhotoSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentPhotoSubmissionRepository
    extends JpaRepository<AssignmentPhotoSubmission, Long> {

  // Belirli ödev + belirli öğrenci için fotoğraf gönderilerini getir
  List<AssignmentPhotoSubmission> findByAssignmentIdAndStudentId(
      Long assignmentId,
      Long studentId
  );
}