package com.sqllab.dto;

import com.sqllab.entity.UserRole;

public class UserDto {
    private Long userId;
    private String name;
    private String email;
    private UserRole role;
    private Long batchId;
    private String batchName;
    private String rollNo;
    private String phone;

    public UserDto() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public Long getBatchId() { return batchId; }
    public void setBatchId(Long batchId) { this.batchId = batchId; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
