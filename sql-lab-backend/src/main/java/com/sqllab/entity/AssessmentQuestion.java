package com.sqllab.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ASSESSMENT_QUESTION")
public class AssessmentQuestion {

    @EmbeddedId
    private AssessmentQuestionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("assessmentId")
    @JoinColumn(name = "assessment_id")
    private Assessment assessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("questionId")
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "seq_no")
    private Integer seqNo;

    public AssessmentQuestion() {}

    public AssessmentQuestion(Assessment assessment, Question question, Integer seqNo) {
        this.id = new AssessmentQuestionId(assessment.getAssessmentId(), question.getQuestionId());
        this.assessment = assessment;
        this.question = question;
        this.seqNo = seqNo;
    }

    public AssessmentQuestionId getId() { return id; }
    public void setId(AssessmentQuestionId id) { this.id = id; }

    public Assessment getAssessment() { return assessment; }
    public void setAssessment(Assessment assessment) { this.assessment = assessment; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Integer getSeqNo() { return seqNo; }
    public void setSeqNo(Integer seqNo) { this.seqNo = seqNo; }
}
