package com.sqllab.dto;

import java.time.LocalDateTime;

public class DemoTableSetDto {
    private Long demoSetId;
    private String setName;
    private String ddlScript;
    private String seedScript;
    private LocalDateTime createdAt;

    public DemoTableSetDto() {}

    public Long getDemoSetId() { return demoSetId; }
    public void setDemoSetId(Long demoSetId) { this.demoSetId = demoSetId; }

    public String getSetName() { return setName; }
    public void setSetName(String setName) { this.setName = setName; }

    public String getDdlScript() { return ddlScript; }
    public void setDdlScript(String ddlScript) { this.ddlScript = ddlScript; }

    public String getSeedScript() { return seedScript; }
    public void setSeedScript(String seedScript) { this.seedScript = seedScript; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
