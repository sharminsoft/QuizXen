package com.suitexen.quizxen.Models;

public class CategoryModel {
    private String categoryName;
    private String totalQuestions;
    private String imageUrl; // Changed from int to String for URL support

    // Constructor
    public CategoryModel(String categoryName, String totalQuestions, String imageUrl) {
        this.categoryName = categoryName;
        this.totalQuestions = totalQuestions;
        this.imageUrl = imageUrl;
    }

    // Getters
    public String getCategoryName() {
        return categoryName;
    }

    public String getTotalQuestions() {
        return totalQuestions;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    // Setters
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setTotalQuestions(String totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}