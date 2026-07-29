package com.sqllab.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AssignmentQuestionId implements Serializable {

    private Long assignmentId;
    private Long questionId;

    public AssignmentQuestionId() {}

    public AssignmentQuestionId(Long assignmentId, Long questionId) {
        this.assignmentId = assignmentId;
        this.questionId = questionId;
    }

    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssignmentQuestionId that = (AssignmentQuestionId) o;
        return Objects.equals(assignmentId, that.assignmentId) && Objects.equals(questionId, that.questionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assignmentId, questionId);
    }
}
