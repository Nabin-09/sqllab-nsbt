package com.sqllab.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ASSIGNMENT_QUESTION")
public class AssignmentQuestion {

    @EmbeddedId
    private AssignmentQuestionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("assignmentId")
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("questionId")
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "seq_no")
    private Integer seqNo;

    public AssignmentQuestion() {}

    public AssignmentQuestion(Assignment assignment, Question question, Integer seqNo) {
        this.id = new AssignmentQuestionId(assignment.getAssignmentId(), question.getQuestionId());
        this.assignment = assignment;
        this.question = question;
        this.seqNo = seqNo;
    }

    public AssignmentQuestionId getId() { return id; }
    public void setId(AssignmentQuestionId id) { this.id = id; }

    public Assignment getAssignment() { return assignment; }
    public void setAssignment(Assignment assignment) { this.assignment = assignment; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Integer getSeqNo() { return seqNo; }
    public void setSeqNo(Integer seqNo) { this.seqNo = seqNo; }
}
