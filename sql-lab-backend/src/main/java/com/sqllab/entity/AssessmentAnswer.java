package com.sqllab.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ASSESSMENT_ANSWER")
public class AssessmentAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "answer_id")
    private Long answerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id")
    private AssessmentSubmission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mcq_option_id")
    private McqOption mcqOption;

    @Lob
    @Column(name = "student_query")
    private String studentQuery;

    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "auto_score", precision = 5, scale = 2)
    private BigDecimal autoScore;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "override_by")
    private AppUser overrideBy;

    @Column(name = "override_reason", length = 500)
    private String overrideReason;

    @Column(name = "overridden_at")
    private LocalDateTime overriddenAt;

    public AssessmentAnswer() {}

    public Long getAnswerId() { return answerId; }
    public void setAnswerId(Long answerId) { this.answerId = answerId; }

    public AssessmentSubmission getSubmission() { return submission; }
    public void setSubmission(AssessmentSubmission submission) { this.submission = submission; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public McqOption getMcqOption() { return mcqOption; }
    public void setMcqOption(McqOption mcqOption) { this.mcqOption = mcqOption; }

    public String getStudentQuery() { return studentQuery; }
    public void setStudentQuery(String studentQuery) { this.studentQuery = studentQuery; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getAutoScore() { return autoScore; }
    public void setAutoScore(BigDecimal autoScore) { this.autoScore = autoScore; }

    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }

    public AppUser getOverrideBy() { return overrideBy; }
    public void setOverrideBy(AppUser overrideBy) { this.overrideBy = overrideBy; }

    public String getOverrideReason() { return overrideReason; }
    public void setOverrideReason(String overrideReason) { this.overrideReason = overrideReason; }

    public LocalDateTime getOverriddenAt() { return overriddenAt; }
    public void setOverriddenAt(LocalDateTime overriddenAt) { this.overriddenAt = overriddenAt; }
}
