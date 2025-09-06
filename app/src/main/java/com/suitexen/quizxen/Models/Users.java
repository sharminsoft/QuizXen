package com.suitexen.quizxen.Models;

import com.google.firebase.Timestamp;

public class Users {
    private String userId;
    private String username;
    private String email;
    private String profileImageUrl;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private boolean isEmailVerified;
    private String signInProvider; // "email" or "google"

    // Default constructor required for Firestore
    public Users() {
    }

    // Constructor for email/password signup
    public Users(String userId, String username, String email) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.profileImageUrl = "";
        this.createdAt = Timestamp.now();
        this.updatedAt = Timestamp.now();
        this.isEmailVerified = false;
        this.signInProvider = "email";
    }

    // Constructor for Google signup
    public Users(String userId, String username, String email, String profileImageUrl, String signInProvider) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.profileImageUrl = profileImageUrl != null ? profileImageUrl : "";
        this.createdAt = Timestamp.now();
        this.updatedAt = Timestamp.now();
        this.isEmailVerified = true; // Google accounts are pre-verified
        this.signInProvider = signInProvider;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public String getSignInProvider() {
        return signInProvider;
    }

    // Setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public void setSignInProvider(String signInProvider) {
        this.signInProvider = signInProvider;
    }
}