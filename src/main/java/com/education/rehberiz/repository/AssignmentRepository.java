package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  // Temel CRUD işlemleri JpaRepository'den geliyor
  // İleride filtre eklenirse buraya yazılır
}