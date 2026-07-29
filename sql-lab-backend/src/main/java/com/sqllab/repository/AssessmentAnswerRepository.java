package com.sqllab.repository;

import com.sqllab.entity.AssessmentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentAnswerRepository extends JpaRepository<AssessmentAnswer, Long> {
    List<AssessmentAnswer> findBySubmission_SubmissionId(Long submissionId);
}
