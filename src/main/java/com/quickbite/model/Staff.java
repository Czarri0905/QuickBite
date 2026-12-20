package com.quickbite.model;

import java.time.LocalDateTime;

public class Staff {
    private int staffId;
    private String fullName;
    private String username;
    private String password;
    private boolean active = true;
    private LocalDateTime createdAt;
    private String role = "CASHIER";

    public Staff() {
    }

    public Staff(String fullName, String username, String password, String role) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        if (role != null) {
            this.role = role;
        }
    }

    public Staff(int staffId, String fullName, String username, String password,
                 boolean active, LocalDateTime createdAt, String role) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.active = active;
        this.createdAt = createdAt;
        this.role = role;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

