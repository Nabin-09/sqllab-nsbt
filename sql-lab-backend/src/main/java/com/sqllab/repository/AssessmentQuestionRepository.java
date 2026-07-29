package com.sqllab.repository;

import com.sqllab.entity.AssessmentQuestion;
import com.sqllab.entity.AssessmentQuestionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, AssessmentQuestionId> {
    List<AssessmentQuestion> findByAssessment_AssessmentIdOrderBySeqNoAsc(Long assessmentId);
}
