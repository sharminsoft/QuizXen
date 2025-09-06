package com.suitexen.quizxen.Models;

public class QuizModel {
    private String category;
    private String correctAnswer;
    private long createdAt;
    private String imagePrompt;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String question;
    private int questionNumber;
    private String documentId;

    // Default constructor required for Firebase
    public QuizModel() {}

    public QuizModel(String category, String correctAnswer, long createdAt, String imagePrompt,
                     String optionA, String optionB, String optionC,
                     String optionD, String question, int questionNumber) {
        this.category = category;
        this.correctAnswer = correctAnswer;
        this.createdAt = createdAt;
        this.imagePrompt = imagePrompt;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.question = question;
        this.questionNumber = questionNumber;
    }

    // Getters
    public String getCategory() { return category; }
    public String getCorrectAnswer() { return correctAnswer; }
    public long getCreatedAt() { return createdAt; }
    public String getImagePrompt() { return imagePrompt; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getQuestion() { return question; }
    public int getQuestionNumber() { return questionNumber; }
    public String getDocumentId() { return documentId; }

    // Setters
    public void setCategory(String category) { this.category = category; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public void setImagePrompt(String imagePrompt) { this.imagePrompt = imagePrompt; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public void setQuestion(String question) { this.question = question; }
    public void setQuestionNumber(int questionNumber) { this.questionNumber = questionNumber; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}