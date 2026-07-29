package com.sqllab.repository;

import com.sqllab.entity.AssignmentQuestion;
import com.sqllab.entity.AssignmentQuestionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentQuestionRepository extends JpaRepository<AssignmentQuestion, AssignmentQuestionId> {
    List<AssignmentQuestion> findByAssignment_AssignmentIdOrderBySeqNoAsc(Long assignmentId);
}
