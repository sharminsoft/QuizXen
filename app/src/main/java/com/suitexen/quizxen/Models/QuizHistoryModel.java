package com.suitexen.quizxen.Models;

import java.util.ArrayList;
import java.util.Date;

public class QuizHistoryModel {
    private String documentId;
    private String quizType;
    private String quizTitle;
    private int totalQuestions;
    private int correctAnswers;
    private int wrongAnswers;
    private int percentage;
    private String meritPosition;
    private String categoryName;
    private String quizId;
    private String subject;
    private Date completedTime;
    private ArrayList<String> correctQuestionIds;
    private ArrayList<String> wrongQuestionIds;
    private ArrayList<String> allQuestionIds;

    // Getters and Setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getQuizType() { return quizType; }
    public void setQuizType(String quizType) { this.quizType = quizType; }

    public String getQuizTitle() { return quizTitle; }
    public void setQuizTitle(String quizTitle) { this.quizTitle = quizTitle; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getWrongAnswers() { return wrongAnswers; }
    public void setWrongAnswers(int wrongAnswers) { this.wrongAnswers = wrongAnswers; }

    public int getPercentage() { return percentage; }
    public void setPercentage(int percentage) { this.percentage = percentage; }

    public String getMeritPosition() { return meritPosition; }
    public void setMeritPosition(String meritPosition) { this.meritPosition = meritPosition; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getQuizId() { return quizId; }
    public void setQuizId(String quizId) { this.quizId = quizId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public Date getCompletedTime() { return completedTime; }
    public void setCompletedTime(Date completedTime) { this.completedTime = completedTime; }

    public ArrayList<String> getCorrectQuestionIds() { return correctQuestionIds; }
    public void setCorrectQuestionIds(ArrayList<String> correctQuestionIds) { this.correctQuestionIds = correctQuestionIds; }

    public ArrayList<String> getWrongQuestionIds() { return wrongQuestionIds; }
    public void setWrongQuestionIds(ArrayList<String> wrongQuestionIds) { this.wrongQuestionIds = wrongQuestionIds; }

    public ArrayList<String> getAllQuestionIds() { return allQuestionIds; }
    public void setAllQuestionIds(ArrayList<String> allQuestionIds) { this.allQuestionIds = allQuestionIds; }
}