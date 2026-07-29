package com.sqllab.dto;

import com.sqllab.entity.QuestionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class QuestionDto {
    private Long questionId;
    private QuestionType questionType;
    private String title;
    private String description;
    private Long demoSetId;
    private String demoSetName;
    private String ddlScript;
    private String seedScript;
    private String correctQuery;
    private Boolean orderSensitive;
    private BigDecimal marks;
    private String difficulty;
    private String tags;
    private List<McqOptionDto> options;
    private LocalDateTime createdAt;

    public QuestionDto() {}

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public QuestionType getQuestionType() { return questionType; }
    public void setQuestionType(QuestionType questionType) { this.questionType = questionType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getDemoSetId() { return demoSetId; }
    public void setDemoSetId(Long demoSetId) { this.demoSetId = demoSetId; }

    public String getDemoSetName() { return demoSetName; }
    public void setDemoSetName(String demoSetName) { this.demoSetName = demoSetName; }

    public String getDdlScript() { return ddlScript; }
    public void setDdlScript(String ddlScript) { this.ddlScript = ddlScript; }

    public String getSeedScript() { return seedScript; }
    public void setSeedScript(String seedScript) { this.seedScript = seedScript; }

    public String getCorrectQuery() { return correctQuery; }
    public void setCorrectQuery(String correctQuery) { this.correctQuery = correctQuery; }

    public Boolean getOrderSensitive() { return orderSensitive; }
    public void setOrderSensitive(Boolean orderSensitive) { this.orderSensitive = orderSensitive; }

    public BigDecimal getMarks() { return marks; }
    public void setMarks(BigDecimal marks) { this.marks = marks; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public List<McqOptionDto> getOptions() { return options; }
    public void setOptions(List<McqOptionDto> options) { this.options = options; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
