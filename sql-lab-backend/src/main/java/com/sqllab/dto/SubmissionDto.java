package com.sqllab.dto;

import com.sqllab.entity.EvaluationStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SubmissionDto {
    private Long submissionId;
    private Long targetId; // assignmentId or assessmentId
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String rollNo;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Boolean isAutoSubmitted;
    private String pdfPath;
    private BigDecimal totalScore;
    private EvaluationStatus evaluationStatus;
    private List<AnswerItemDto> answers;

    public SubmissionDto() {}

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public Boolean getIsAutoSubmitted() { return isAutoSubmitted; }
    public void setIsAutoSubmitted(Boolean isAutoSubmitted) { this.isAutoSubmitted = isAutoSubmitted; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public EvaluationStatus getEvaluationStatus() { return evaluationStatus; }
    public void setEvaluationStatus(EvaluationStatus evaluationStatus) { this.evaluationStatus = evaluationStatus; }

    public List<AnswerItemDto> getAnswers() { return answers; }
    public void setAnswers(List<AnswerItemDto> answers) { this.answers = answers; }
}
