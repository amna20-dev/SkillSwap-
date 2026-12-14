package com.example.skillswap.models;

import com.google.firebase.Timestamp;

public class Skill {

    private String skillName;
    private String category;
    private String description;
    private String userId;
    private String userName;
    private String userEmail;
    private Timestamp createdAt;

    // Empty constructor required by Firestore
    public Skill() {
    }

    public Skill(
            String skillName,
            String category,
            String description,
            String userId,
            String userName,
            String userEmail,
            Timestamp createdAt
    ) {
        this.skillName = skillName;
        this.category = category;
        this.description = description;
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.createdAt = createdAt;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
