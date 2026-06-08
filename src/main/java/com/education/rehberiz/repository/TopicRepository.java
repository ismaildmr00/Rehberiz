package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

  // Sınav türüne göre konuları sıralı getir
  // örn: examType = "TYT" → TYT konularını order_index'e göre sıralı getirir
  List<Topic> findByExamTypeOrderByOrderIndexAsc(String examType);

  // Tüm konuları sıralı getir (sınav türü filtresi olmadan)
  List<Topic> findAllByOrderByOrderIndexAsc();
}