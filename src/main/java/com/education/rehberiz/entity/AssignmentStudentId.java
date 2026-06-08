package com.education.rehberiz.entity;

import lombok.*;

import java.io.Serializable;

// Composite PK: assignment_id + student_id
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class AssignmentStudentId implements Serializable {
  private Long assignmentId;
  private Long studentId;
}