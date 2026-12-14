package com.example.skillswap.models;

public class Student {

    private String userId;
    private String fullName;
    private String email;
    private String profileImage;
    private String bio;

    // Empty constructor
    public Student() {
    }

    public Student(
            String userId,
            String fullName,
            String email,
            String profileImage,
            String bio
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.profileImage = profileImage;
        this.bio = bio;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
