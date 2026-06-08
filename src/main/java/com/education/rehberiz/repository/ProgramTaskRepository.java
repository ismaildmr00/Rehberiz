package com.education.rehberiz.repository;

import com.education.rehberiz.entity.ProgramTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProgramTaskRepository extends JpaRepository<ProgramTask, Long> {

  // Belirli haftanın görevlerini getir
  // weekDate = o haftanın Pazartesi tarihi
  List<ProgramTask> findByWeekDate(LocalDate weekDate);

  // Belirli hafta + belirli gün için görevleri getir
  List<ProgramTask> findByWeekDateAndDayOfWeek(LocalDate weekDate, Integer dayOfWeek);
}