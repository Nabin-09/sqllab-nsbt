package com.sqllab.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AssessmentDto {
    private Long assessmentId;
    private String title;
    private Long batchId;
    private String batchName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<QuestionDto> questions;
    private LocalDateTime createdAt;
    private String status; // UPCOMING, ACTIVE, ENDED
    private Boolean isStarted;
    private Boolean isSubmitted;
    private SubmissionDto submission;

    public AssessmentDto() {}

    public Long getAssessmentId() { return assessmentId; }
    public void setAssessmentId(Long assessmentId) { this.assessmentId = assessmentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public List<QuestionDto> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDto> questions) { this.questions = questions; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getIsStarted() { return isStarted; }
    public void setIsStarted(Boolean isStarted) { this.isStarted = isStarted; }

    public Boolean getIsSubmitted() { return isSubmitted; }
    public void setIsSubmitted(Boolean isSubmitted) { this.isSubmitted = isSubmitted; }

    public SubmissionDto getSubmission() { return submission; }
    public void setSubmission(SubmissionDto submission) { this.submission = submission; }
}
