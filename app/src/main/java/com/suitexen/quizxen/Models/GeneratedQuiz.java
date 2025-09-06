package com.suitexen.quizxen.Models;

public class GeneratedQuiz {
    private String subject;
    private String difficulty;
    private String language;
    private int questionCount;
    private long createdAt;
    private String quizId;

    // Default constructor
    public GeneratedQuiz() {
    }

    // Constructor with parameters


    public GeneratedQuiz(String subject, String difficulty, String language, int questionCount, long createdAt, String quizId) {
        this.subject = subject;
        this.difficulty = difficulty;
        this.language = language;
        this.questionCount = questionCount;
        this.createdAt = createdAt;
        this.quizId = quizId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getQuizId() {
        return quizId;
    }

    public void setQuizId(String quizId) {
        this.quizId = quizId;
    }

    // Helper method to get formatted date
    public String getFormattedDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(createdAt));
    }

    // Helper method to get time ago
    public String getTimeAgo() {
        long currentTime = System.currentTimeMillis();
        long timeDifference = currentTime - createdAt;

        long seconds = timeDifference / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else {
            return "Just now";
        }
    }

    @Override
    public String toString() {
        return "GeneratedQuiz{" +
                "subject='" + subject + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", language='" + language + '\'' +
                ", questionCount=" + questionCount +
                ", createdAt=" + createdAt +
                ", quizId='" + quizId + '\'' +
                '}';
    }
}