package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {

  // Belirli öğrencinin randevularını getir
  List<Meeting> findByStudentId(Long studentId);

  // Duruma göre tüm randevuları getir (öğretmen için)
  // örn: status = "scheduled"
  List<Meeting> findByStatus(String status);

  // Belirli öğrencinin belirli durumdaki randevularını getir
  List<Meeting> findByStudentIdAndStatus(Long studentId, String status);

  // Tarihe göre sıralı getir
  List<Meeting> findByStudentIdOrderByDateAsc(Long studentId);
}