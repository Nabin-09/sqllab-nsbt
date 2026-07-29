package com.sqllab.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AnswerItemDto {
    private Long answerId;
    private Long questionId;
    private String questionTitle;
    private Long mcqOptionId;
    private String mcqOptionText;
    private String studentQuery;
    private BigDecimal score;
    private BigDecimal autoScore;
    private BigDecimal maxMarks;
    private String overrideByName;
    private String overrideReason;
    private LocalDateTime overriddenAt;

    public AnswerItemDto() {}

    public Long getAnswerId() { return answerId; }
    public void setAnswerId(Long answerId) { this.answerId = answerId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getQuestionTitle() { return questionTitle; }
    public void setQuestionTitle(String questionTitle) { this.questionTitle = questionTitle; }

    public Long getMcqOptionId() { return mcqOptionId; }
    public void setMcqOptionId(Long mcqOptionId) { this.mcqOptionId = mcqOptionId; }

    public String getMcqOptionText() { return mcqOptionText; }
    public void setMcqOptionText(String mcqOptionText) { this.mcqOptionText = mcqOptionText; }

    public String getStudentQuery() { return studentQuery; }
    public void setStudentQuery(String studentQuery) { this.studentQuery = studentQuery; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getAutoScore() { return autoScore; }
    public void setAutoScore(BigDecimal autoScore) { this.autoScore = autoScore; }

    public BigDecimal getMaxMarks() { return maxMarks; }
    public void setMaxMarks(BigDecimal maxMarks) { this.maxMarks = maxMarks; }

    public String getOverrideByName() { return overrideByName; }
    public void setOverrideByName(String overrideByName) { this.overrideByName = overrideByName; }

    public String getOverrideReason() { return overrideReason; }
    public void setOverrideReason(String overrideReason) { this.overrideReason = overrideReason; }

    public LocalDateTime getOverriddenAt() { return overriddenAt; }
    public void setOverriddenAt(LocalDateTime overriddenAt) { this.overriddenAt = overriddenAt; }
}
