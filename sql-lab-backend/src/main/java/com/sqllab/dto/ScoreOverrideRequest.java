package com.sqllab.dto;

import java.math.BigDecimal;

public class ScoreOverrideRequest {
    private BigDecimal newScore;
    private String reason;

    public ScoreOverrideRequest() {}

    public BigDecimal getNewScore() { return newScore; }
    public void setNewScore(BigDecimal newScore) { this.newScore = newScore; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
