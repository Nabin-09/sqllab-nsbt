package com.sqllab.entity;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "INSTRUCTOR_PROFILE")
public class InstructorProfile implements Persistable<Long> {

    @Id
    @Column(name = "instructor_id")
    private Long instructorId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", referencedColumnName = "user_id")
    private AppUser user;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "bio", length = 1000)
    private String bio;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Transient
    private boolean isNewEntity = true;

    public InstructorProfile() {}

    public InstructorProfile(AppUser user, String designation) {
        this.user = user;
        if (user != null) {
            this.instructorId = user.getUserId();
        }
        this.designation = designation;
    }

    @Override
    public Long getId() {
        return instructorId;
    }

    @Override
    public boolean isNew() {
        return isNewEntity;
    }

    @PostLoad
    @PostPersist
    public void markNotNew() {
        this.isNewEntity = false;
    }

    public Long getInstructorId() { return instructorId; }
    public void setInstructorId(Long instructorId) { this.instructorId = instructorId; }

    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { 
        this.user = user; 
        if (user != null) {
            this.instructorId = user.getUserId();
        }
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
