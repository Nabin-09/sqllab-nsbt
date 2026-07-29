package com.sqllab.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "DEMO_TABLE_SET")
public class DemoTableSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "demo_set_id")
    private Long demoSetId;

    @Column(name = "set_name", nullable = false, length = 150)
    private String setName;

    @Lob
    @Column(name = "ddl_script", nullable = false)
    private String ddlScript;

    @Lob
    @Column(name = "seed_script", nullable = false)
    private String seedScript;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public DemoTableSet() {}

    public DemoTableSet(String setName, String ddlScript, String seedScript, AppUser createdBy) {
        this.setName = setName;
        this.ddlScript = ddlScript;
        this.seedScript = seedScript;
        this.createdBy = createdBy;
    }

    public Long getDemoSetId() { return demoSetId; }
    public void setDemoSetId(Long demoSetId) { this.demoSetId = demoSetId; }

    public String getSetName() { return setName; }
    public void setSetName(String setName) { this.setName = setName; }

    public String getDdlScript() { return ddlScript; }
    public void setDdlScript(String ddlScript) { this.ddlScript = ddlScript; }

    public String getSeedScript() { return seedScript; }
    public void setSeedScript(String seedScript) { this.seedScript = seedScript; }

    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
