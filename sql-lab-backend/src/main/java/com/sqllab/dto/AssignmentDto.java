package com.sqllab.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AssignmentDto {
    private Long assignmentId;
    private String title;
    private Long batchId;
    private String batchName;
    private LocalDateTime deadline;
    private String instructions;
    private String pdfPath;
    private List<QuestionDto> questions;
    private LocalDateTime createdAt;
    private Boolean isSubmitted;
    private SubmissionDto submission;

    public AssignmentDto() {}

    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public List<QuestionDto> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDto> questions) { this.questions = questions; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsSubmitted() { return isSubmitted; }
    public void setIsSubmitted(Boolean isSubmitted) { this.isSubmitted = isSubmitted; }

    public SubmissionDto getSubmission() { return submission; }
    public void setSubmission(SubmissionDto submission) { this.submission = submission; }
}
