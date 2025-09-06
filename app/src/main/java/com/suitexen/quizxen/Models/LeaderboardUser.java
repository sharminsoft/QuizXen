package com.suitexen.quizxen.Models;

public class LeaderboardUser {
    private String name;
    private String score;
    private String profileImageUrl;
    private String userId;
    private int totalCorrectAnswers;
    private int totalQuizzes;
    private String level;
    private int rank;

    // Default constructor
    public LeaderboardUser() {
    }

    // Constructor with basic info (for backward compatibility)
    public LeaderboardUser(String name, String score, String profileImageUrl) {
        this.name = name;
        this.score = score;
        this.profileImageUrl = profileImageUrl;
        this.userId = "";
        this.totalCorrectAnswers = 0;
        this.totalQuizzes = 0;
        this.level = "Novice";
        this.rank = 0;
    }

    // Full constructor
    public LeaderboardUser(String name, String score, String profileImageUrl, String userId,
                           int totalCorrectAnswers, int totalQuizzes, String level) {
        this.name = name;
        this.score = score;
        this.profileImageUrl = profileImageUrl;
        this.userId = userId;
        this.totalCorrectAnswers = totalCorrectAnswers;
        this.totalQuizzes = totalQuizzes;
        this.level = level;
        this.rank = 0;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getTotalCorrectAnswers() {
        return totalCorrectAnswers;
    }

    public void setTotalCorrectAnswers(int totalCorrectAnswers) {
        this.totalCorrectAnswers = totalCorrectAnswers;
    }

    public int getTotalQuizzes() {
        return totalQuizzes;
    }

    public void setTotalQuizzes(int totalQuizzes) {
        this.totalQuizzes = totalQuizzes;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    // Utility method to get accuracy percentage
    public double getAccuracyPercentage() {
        if (totalQuizzes == 0) return 0.0;
        return (double) totalCorrectAnswers / totalQuizzes * 100;
    }

    // Utility method to get score as integer
    public int getScoreAsInt() {
        try {
            return Integer.parseInt(score);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Utility method to get formatted accuracy
    public String getFormattedAccuracy() {
        return String.format("%.1f%%", getAccuracyPercentage());
    }

    // Utility method to check if user has valid stats
    public boolean hasValidStats() {
        return totalQuizzes > 0 && getScoreAsInt() > 0;
    }

    @Override
    public String toString() {
        return "LeaderboardUser{" +
                "name='" + name + '\'' +
                ", score='" + score + '\'' +
                ", userId='" + userId + '\'' +
                ", totalCorrectAnswers=" + totalCorrectAnswers +
                ", totalQuizzes=" + totalQuizzes +
                ", level='" + level + '\'' +
                ", rank=" + rank +
                '}';
    }
}