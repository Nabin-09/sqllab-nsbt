package com.sqllab.repository;

import com.sqllab.entity.AssessmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AssessmentSubmissionRepository extends JpaRepository<AssessmentSubmission, Long> {
    Optional<AssessmentSubmission> findByAssessment_AssessmentIdAndStudent_UserId(Long assessmentId, Long studentId);
    List<AssessmentSubmission> findByAssessment_AssessmentId(Long assessmentId);
    List<AssessmentSubmission> findBySubmittedAtIsNullAndAssessment_EndTimeBefore(LocalDateTime now);
}
