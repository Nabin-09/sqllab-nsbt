package com.sqllab.repository;

import com.sqllab.entity.AssignmentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentAnswerRepository extends JpaRepository<AssignmentAnswer, Long> {
    List<AssignmentAnswer> findBySubmission_SubmissionId(Long submissionId);
}
