package com.education.rehberiz.entity;

import lombok.*;

import java.io.Serializable;

// Composite Primary Key sınıfı
// student_id + topic_id birlikte PK oluşturuyor
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class StudentTopicProgressId implements Serializable {
  private Long studentId;
  private Long topicId;
}