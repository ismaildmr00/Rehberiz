package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Alarm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlarmRepository extends JpaRepository<Alarm, Long> {

  // Kullanıcının tüm alarmlarını getir
  List<Alarm> findByUserId(Long userId);

  // Kullanıcının aktif alarmlarını getir
  List<Alarm> findByUserIdAndActiveTrue(Long userId);
}