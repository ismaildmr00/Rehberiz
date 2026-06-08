package com.education.rehberiz.entity;

import lombok.*;

import java.io.Serializable;

// Composite PK: task_id + student_id
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ProgramTaskStudentId implements Serializable {
  private Long taskId;
  private Long studentId;
}