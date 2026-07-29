package com.sqllab.repository;

import com.sqllab.entity.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {
    Optional<AssignmentSubmission> findByAssignment_AssignmentIdAndStudent_UserId(Long assignmentId, Long studentId);
    List<AssignmentSubmission> findByAssignment_AssignmentId(Long assignmentId);
}
