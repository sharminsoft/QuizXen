package com.suitexen.quizxen.Activitys;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.suitexen.quizxen.Models.QuizModel;
import com.suitexen.quizxen.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizActivity extends AppCompatActivity {

    private static final long NEXT_QUESTION_DELAY = 2500;
    private static final int QUIZ_QUESTION_LIMIT = 10;
    private static final long QUESTION_TIME_LIMIT = 30000; // 30 seconds

    // Data variables
    private String categoryName, subject, quizId, from;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private List<QuizModel> quizList;
    private int currentQuizIndex = 0;
    private int correctAnswers = 0;
    private int wrongAnswers = 0;
    private Map<String, String> wrongQuestionsMap;
    private List<String> correctQuestionIds;
    private List<String> wrongQuestionIds;

    // UI Components
    private LinearLayout loadingContainer, quizContainer;
    private ProgressBar loadingProgress;
    private TextView loadingText;
    private ImageButton closeButton;
    private TextView categoryTitle, questionCounter;
    private ProgressBar timerProgress, progressBar;
    private TextView timerText;
    private CardView questionTxtCard;
    private TextView questionText;
    private Button option1, option2, option3, option4;

    // Option number circles (new elements)
    private TextView optionNumber1, optionNumber2, optionNumber3, optionNumber4;
    private RelativeLayout optionContainer1, optionContainer2, optionContainer3, optionContainer4;

    // Timer and Animation
    private CountDownTimer questionTimer;
    private Handler nextQuestionHandler;
    private boolean isAnswerSelected = false;
    private boolean isQuizActive = false;

    // Sound Effects
    private MediaPlayer correctSound;
    private MediaPlayer wrongSound;
    private MediaPlayer timeUpSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        categoryName = getIntent().getStringExtra("categoryName");
        subject = getIntent().getStringExtra("subject");
        quizId = getIntent().getStringExtra("quizId");
        from = getIntent().getStringExtra("from");

        initializeComponents();
        initializeSounds();

        if (from != null && from.equals("QuizBootFragment")) {
            startBootQuiz();
        } else {
            startCategoryQuiz();
        }
    }

    private void initializeSounds() {
        try {
            // Initialize sound effects
            // You'll need to add these sound files to your res/raw folder
            correctSound = MediaPlayer.create(this, R.raw.correct_sound); // Add correct_answer.mp3 to res/raw
            wrongSound = MediaPlayer.create(this, R.raw.wrong_sound); // Add wrong_answer.mp3 to res/raw
            timeUpSound = MediaPlayer.create(this, R.raw.time_up); // Add time_up.mp3 to res/raw
        } catch (Exception e) {
            // Handle case where sound files might not exist
            e.printStackTrace();
        }
    }

    private void playCorrectSound() {
        try {
            if (correctSound != null) {
                correctSound.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playWrongSound() {
        try {
            if (wrongSound != null) {
                wrongSound.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playTimeUpSound() {
        try {
            if (timeUpSound != null) {
                timeUpSound.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startBootQuiz() {
        showLoadingState();
        loadBootQuizFromFirestore();
    }

    private void loadBootQuizFromFirestore() {
        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        if (quizId == null) {
            showError("Quiz initialization failed!");
            return;
        }

        // Get current user ID - you'll need to implement this based on your auth system
        String userId = mAuth.getCurrentUser().getUid(); // This method needs to be implemented

        if (userId == null) {
            showError("User not authenticated!");
            return;
        }

        // Update loading text for boot quiz
        if (loadingText != null) {
            loadingText.setText("Loading quiz questions...");
        }

        db.collection("Users")
                .document(userId)
                .collection("GeneratedQuiz")
                .document(quizId)
                .collection("Questions")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        quizList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            QuizModel quiz = document.toObject(QuizModel.class);
                            quiz.setDocumentId(document.getId());
                            quizList.add(quiz);
                        }

                        if (!quizList.isEmpty()) {
                            // For generated quiz, we might want to keep the original order
                            // or shuffle based on quiz settings
                            // Collections.shuffle(quizList); // Uncomment if you want to shuffle

                            // No need to limit to 10 for generated quiz as it's already customized
                            // But you can apply limit if needed
                            if (quizList.size() > QUIZ_QUESTION_LIMIT) {
                                quizList = quizList.subList(0, QUIZ_QUESTION_LIMIT);
                            }

                            hideLoadingState();
                            resetQuizState();
                            displayCurrentQuestion();
                        } else {
                            showError("No questions found in this quiz!");
                        }
                    } else {
                        String errorMessage = "Failed to load quiz";
                        if (task.getException() != null) {
                            errorMessage += ": " + task.getException().getMessage();
                        }
                        showError(errorMessage);
                    }
                })
                .addOnFailureListener(e -> {
                    showError("Network error: " + e.getMessage());
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cleanupResources();
        releaseSounds();
    }

    private void releaseSounds() {
        try {
            if (correctSound != null) {
                correctSound.release();
                correctSound = null;
            }
            if (wrongSound != null) {
                wrongSound.release();
                wrongSound = null;
            }
            if (timeUpSound != null) {
                timeUpSound.release();
                timeUpSound = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeComponents() {
        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        quizList = new ArrayList<>();
        wrongQuestionsMap = new HashMap<>();
        correctQuestionIds = new ArrayList<>();
        wrongQuestionIds = new ArrayList<>();
        nextQuestionHandler = new Handler(Looper.getMainLooper());

        // Initialize UI components
        loadingContainer = findViewById(R.id.loadingContainer);
        quizContainer = findViewById(R.id.quizContainer);
        loadingProgress = findViewById(R.id.loadingProgress);
        loadingText = findViewById(R.id.loadingText);
        closeButton = findViewById(R.id.closeButton);
        categoryTitle = findViewById(R.id.categoryTitle);
        questionCounter = findViewById(R.id.questionCounter);
        timerProgress = findViewById(R.id.timerProgress);
        timerText = findViewById(R.id.timerText);
        progressBar = findViewById(R.id.progressBar);
        questionText = findViewById(R.id.questionText);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);

        optionNumber1 = findViewById(R.id.optionNumber1);
        optionNumber2 = findViewById(R.id.optionNumber2);
        optionNumber3 = findViewById(R.id.optionNumber3);
        optionNumber4 = findViewById(R.id.optionNumber4);

        // Initialize option containers (RelativeLayout references)
        // These containers should be found by their parent layout
        if (option1 != null) optionContainer1 = (RelativeLayout) option1.getParent();
        if (option2 != null) optionContainer2 = (RelativeLayout) option2.getParent();
        if (option3 != null) optionContainer3 = (RelativeLayout) option3.getParent();
        if (option4 != null) optionContainer4 = (RelativeLayout) option4.getParent();

        // Set button tags
        option1.setTag("A");
        option2.setTag("B");
        option3.setTag("C");
        option4.setTag("D");

        if (from != null && from.equals("QuizBootFragment")){
            categoryTitle.setText(subject);
        } else {
            // Set category title
            if (categoryTitle != null && categoryName != null) {
                categoryTitle.setText(categoryName);
            }
        }

        // Setup click listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        if (closeButton != null) {
            closeButton.setOnClickListener(v -> showExitConfirmDialog());
        }

        View.OnClickListener optionClickListener = v -> {
            if (isAnswerSelected || !isQuizActive) return;

            isAnswerSelected = true;
            stopTimer();
            Button clickedButton = (Button) v;
            String selectedOption = (String) clickedButton.getTag();
            handleAnswerSelection(selectedOption, clickedButton);
        };

        if (option1 != null) option1.setOnClickListener(optionClickListener);
        if (option2 != null) option2.setOnClickListener(optionClickListener);
        if (option3 != null) option3.setOnClickListener(optionClickListener);
        if (option4 != null) option4.setOnClickListener(optionClickListener);
    }

    private void startCategoryQuiz() {
        showLoadingState();
        loadQuizFromFirestore();
    }

    private void showLoadingState() {
        if (loadingContainer != null) {
            loadingContainer.setVisibility(View.VISIBLE);
        }
        if (quizContainer != null) {
            quizContainer.setVisibility(View.GONE);
        }
        if (loadingText != null) {
            if (from != null && from.equals("QuizBootFragment")) {
                loadingText.setText("Loading quiz questions...");
            } else if (categoryName != null) {
                loadingText.setText("Loading " + categoryName + " questions...");
            }
        }
    }

    private void hideLoadingState() {
        if (loadingContainer != null) {
            loadingContainer.setVisibility(View.GONE);
        }
        if (quizContainer != null) {
            quizContainer.setVisibility(View.VISIBLE);
        }
    }

    private void loadQuizFromFirestore() {
        if (db == null || categoryName == null) {
            showError("Quiz initialization failed!");
            return;
        }

        db.collection("CategoryQuizzes")
                .document(categoryName)
                .collection("Questions")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        quizList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            QuizModel quiz = document.toObject(QuizModel.class);
                            quiz.setDocumentId(document.getId());
                            quizList.add(quiz);
                        }

                        if (!quizList.isEmpty()) {
                            // Shuffle and limit to 10 questions
                            Collections.shuffle(quizList);
                            if (quizList.size() > QUIZ_QUESTION_LIMIT) {
                                quizList = quizList.subList(0, QUIZ_QUESTION_LIMIT);
                            }

                            hideLoadingState();
                            resetQuizState();
                            displayCurrentQuestion();
                        } else {
                            showError("No questions found for " + categoryName + "!");
                        }
                    } else {
                        showError("Failed to load quiz: " +
                                (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                    }
                });
    }

    private void resetQuizState() {
        currentQuizIndex = 0;
        correctAnswers = 0;
        wrongAnswers = 0;
        wrongQuestionsMap.clear();
        correctQuestionIds.clear();
        wrongQuestionIds.clear();
        isQuizActive = true;
    }

    private void displayCurrentQuestion() {
        if (currentQuizIndex >= quizList.size()) {
            goToResultActivity();
            return;
        }

        isAnswerSelected = false;
        QuizModel currentQuiz = quizList.get(currentQuizIndex);

        // Update progress and counter
        updateProgress();

        // Animate question transition
        animateQuestionTransition(currentQuiz);

        // Start timer
        startTimer();
    }

    private void updateProgress() {
        float progress = ((currentQuizIndex + 1) * 100f) / quizList.size();

        // Animate progress bar (even though it's hidden, keep for compatibility)
        if (progressBar != null) {
            ObjectAnimator progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", (int) progress);
            progressAnimator.setDuration(500);
            progressAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            progressAnimator.start();
        }

        // Update question counter with modern format
        if (questionCounter != null) {
            String counterText = String.format("%02d/%02d", currentQuizIndex + 1, quizList.size());
            questionCounter.setText(counterText);
        }
    }

    private void animateQuestionTransition(QuizModel quiz) {
        if (quizContainer == null) return;

        // Fade out current content
        quizContainer.animate()
                .alpha(0.3f)
                .setDuration(300)
                .withEndAction(() -> {
                    // Update content
                    updateQuestionContent(quiz);

                    // Fade in new content
                    quizContainer.animate()
                            .alpha(1f)
                            .setDuration(400)
                            .start();

                    // Animate options appearing
                    animateOptionsIn();
                })
                .start();
    }

    private void updateQuestionContent(QuizModel quiz) {
        if (questionText != null) {
            questionText.setText(quiz.getQuestion());
        }
        if (option1 != null) {
            option1.setText(quiz.getOptionA());
        }
        if (option2 != null) {
            option2.setText(quiz.getOptionB());
        }
        if (option3 != null) {
            option3.setText(quiz.getOptionC());
        }
        if (option4 != null) {
            option4.setText(quiz.getOptionD());
        }


        resetButtonStates();
    }

    private void animateOptionsIn() {
        RelativeLayout[] containers = {optionContainer1, optionContainer2, optionContainer3, optionContainer4};

        for (int i = 0; i < containers.length; i++) {
            RelativeLayout container = containers[i];
            if (container == null) continue;

            container.setAlpha(0f);
            container.setTranslationY(50f);

            container.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 100)
                    .setDuration(400)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }
    }

    private void startTimer() {
        if (timerProgress != null) {
            timerProgress.setProgress(30);
        }
        if (timerText != null) {
            timerText.setText("30");
        }

        questionTimer = new CountDownTimer(QUESTION_TIME_LIMIT, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                if (timerText != null) {
                    timerText.setText(String.valueOf(secondsLeft));
                }
                if (timerProgress != null) {
                    timerProgress.setProgress(secondsLeft);
                }

                // Change color when time is running out
                if (secondsLeft <= 10 && timerText != null) {
                    timerText.setTextColor(ContextCompat.getColor(QuizActivity.this, android.R.color.holo_red_light));
                    // Add pulse animation
                    if (secondsLeft <= 5) {
                        animateTimerPulse();
                    }
                }
            }

            @Override
            public void onFinish() {
                if (!isAnswerSelected) {
                    handleTimeUp();
                }
            }
        };
        questionTimer.start();
    }

    private void animateTimerPulse() {
        if (timerText == null) return;

        timerText.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(200)
                .withEndAction(() -> {
                    if (timerText != null) {
                        timerText.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(200)
                                .start();
                    }
                })
                .start();
    }

    private void stopTimer() {
        if (questionTimer != null) {
            questionTimer.cancel();
        }
        if (timerText != null) {
            timerText.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            timerText.setScaleX(1f);
            timerText.setScaleY(1f);
        }
    }

    private void handleTimeUp() {
        isAnswerSelected = true;
        wrongAnswers++;

        // Play time up sound
        playTimeUpSound();

        if (currentQuizIndex < quizList.size()) {
            QuizModel currentQuiz = quizList.get(currentQuizIndex);
            wrongQuestionsMap.put(currentQuiz.getQuestion(), currentQuiz.getCorrectAnswer());
            wrongQuestionIds.add(currentQuiz.getDocumentId());

            disableAllOptionButtons();
            highlightCorrectAnswer(currentQuiz.getCorrectAnswer());

            Toast.makeText(this, "⏰ Time's up! Correct answer: " +
                    getCorrectAnswerText(currentQuiz.getCorrectAnswer()), Toast.LENGTH_LONG).show();
        }

        // Move to next question
        if (nextQuestionHandler != null) {
            nextQuestionHandler.postDelayed(() -> {
                currentQuizIndex++;
                displayCurrentQuestion();
            }, NEXT_QUESTION_DELAY);
        }
    }

    private void handleAnswerSelection(String selectedOption, Button selectedButton) {
        if (currentQuizIndex >= quizList.size()) return;

        QuizModel currentQuiz = quizList.get(currentQuizIndex);
        String correctAnswer = currentQuiz.getCorrectAnswer();

        disableAllOptionButtons();

        if (selectedOption.equals(correctAnswer)) {
            correctAnswers++;
            correctQuestionIds.add(currentQuiz.getDocumentId());
            showCorrectAnswerAnimation(selectedButton);
            playCorrectSound(); // Play correct sound
        } else {
            wrongAnswers++;
            wrongQuestionsMap.put(currentQuiz.getQuestion(), correctAnswer);
            wrongQuestionIds.add(currentQuiz.getDocumentId());
            showWrongAnswerAnimation(selectedButton, correctAnswer);
            playWrongSound(); // Play wrong sound
        }

        // Move to next question after delay
        if (nextQuestionHandler != null) {
            nextQuestionHandler.postDelayed(() -> {
                currentQuizIndex++;
                displayCurrentQuestion();
            }, NEXT_QUESTION_DELAY);
        }
    }

    private void showCorrectAnswerAnimation(Button correctButton) {
        if (correctButton == null) return;

        // Create custom correct background color
        correctButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_green_light)));
        correctButton.setTextColor(ContextCompat.getColor(this, android.R.color.white));

        // Update corresponding option number circle
        TextView optionNumber = getOptionNumberByButton(correctButton);
        if (optionNumber != null) {
            optionNumber.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_green_light)));
            optionNumber.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }

        // Scale and bounce animation
        correctButton.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(200)
                .withEndAction(() -> {
                    if (correctButton != null) {
                        correctButton.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(200)
                                .start();
                    }
                })
                .start();

        // Success particle effect (simulate with multiple small animations)
        createSuccessEffect(correctButton);

        Toast.makeText(this, "🎉 Excellent! Correct answer!", Toast.LENGTH_SHORT).show();
    }

    private void showWrongAnswerAnimation(Button wrongButton, String correctAnswer) {
        if (wrongButton == null) return;

        // Create custom wrong background color
        wrongButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_red_light)));
        wrongButton.setTextColor(ContextCompat.getColor(this, android.R.color.white));

        // Update corresponding option number circle
        TextView optionNumber = getOptionNumberByButton(wrongButton);
        if (optionNumber != null) {
            optionNumber.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_red_light)));
            optionNumber.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }

        // Shake animation
        ObjectAnimator shakeAnimator = ObjectAnimator.ofFloat(wrongButton, "translationX",
                0, 25, -25, 25, -25, 15, -15, 6, -6, 0);
        shakeAnimator.setDuration(600);
        shakeAnimator.start();

        highlightCorrectAnswer(correctAnswer);

        Toast.makeText(this, "❌ Wrong! Correct answer: " +
                getCorrectAnswerText(correctAnswer), Toast.LENGTH_LONG).show();
    }

    private void createSuccessEffect(Button button) {
        // Simplified success effect - just visual feedback without complex animations
        // that might cause issues
        if (button != null) {
            button.animate()
                    .alpha(0.7f)
                    .setDuration(100)
                    .withEndAction(() -> {
                        if (button != null) {
                            button.animate()
                                    .alpha(1f)
                                    .setDuration(100)
                                    .start();
                        }
                    })
                    .start();
        }
    }

    private void highlightCorrectAnswer(String correctAnswerLetter) {
        Button correctButton = getButtonByLetter(correctAnswerLetter);
        TextView optionNumber = getOptionNumberByButton(correctButton);

        if (correctButton != null) {
            // Highlight with green color
            correctButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_green_light)));
            correctButton.setTextColor(ContextCompat.getColor(this, android.R.color.white));

            if (optionNumber != null) {
                optionNumber.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.holo_green_light)));
                optionNumber.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            }

            // Gentle pulse animation for correct answer
            correctButton.animate()
                    .scaleX(1.03f)
                    .scaleY(1.03f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        if (correctButton != null) {
                            correctButton.animate()
                                    .scaleX(1.0f)
                                    .scaleY(1.0f)
                                    .setDuration(300)
                                    .start();
                        }
                    })
                    .start();
        }
    }

    private Button getButtonByLetter(String letter) {
        switch (letter) {
            case "A": return option1;
            case "B": return option2;
            case "C": return option3;
            case "D": return option4;
            default: return null;
        }
    }

    private TextView getOptionNumberByButton(Button button) {
        if (button == option1) return optionNumber1;
        if (button == option2) return optionNumber2;
        if (button == option3) return optionNumber3;
        if (button == option4) return optionNumber4;
        return null;
    }

    private String getCorrectAnswerText(String correctAnswerLetter) {
        if (currentQuizIndex >= quizList.size()) return "";

        QuizModel currentQuiz = quizList.get(currentQuizIndex);
        switch (correctAnswerLetter) {
            case "A": return currentQuiz.getOptionA();
            case "B": return currentQuiz.getOptionB();
            case "C": return currentQuiz.getOptionC();
            case "D": return currentQuiz.getOptionD();
            default: return "";
        }
    }

    private void resetButtonStates() {
        Button[] buttons = {option1, option2, option3, option4};
        TextView[] optionNumbers = {optionNumber1, optionNumber2, optionNumber3, optionNumber4};

        for (int i = 0; i < buttons.length; i++) {
            Button button = buttons[i];
            TextView optionNumber = optionNumbers[i];

            if (button != null) {
                // Reset button states
                button.setEnabled(true);
                button.setBackground(ContextCompat.getDrawable(this, R.drawable.option_button_modern));
                button.setBackgroundTintList(null);
                button.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                button.setScaleX(1.0f);
                button.setScaleY(1.0f);
                button.setTranslationX(0f);
                button.setTranslationY(0f);
                button.setAlpha(1f);
            }

            if (optionNumber != null) {
                // Reset option number circle states
                optionNumber.setBackground(ContextCompat.getDrawable(this, R.drawable.option_number_circle));
                optionNumber.setBackgroundTintList(null);
                optionNumber.setTextColor(ContextCompat.getColor(this, R.color.primary_color));
            }
        }
    }

    private void disableAllOptionButtons() {
        if (option1 != null) option1.setEnabled(false);
        if (option2 != null) option2.setEnabled(false);
        if (option3 != null) option3.setEnabled(false);
        if (option4 != null) option4.setEnabled(false);
    }

    private void showExitConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Quiz")
                .setMessage("Are you sure you want to exit the quiz? Your progress will be lost.")
                .setPositiveButton("Exit", (dialog, which) -> {
                    cleanupResources();
                    finish();
                })
                .setNegativeButton("Continue", null)
                .show();
    }

    private void goToResultActivity() {
        cleanupResources();
        isQuizActive = false;

        Intent resultIntent = new Intent(this, ResultActivity.class);

        // Use subject for Boot Quiz, categoryName for Category Quiz
        String displayCategory = (from != null && from.equals("QuizBootFragment")) ? subject : categoryName;
        resultIntent.putExtra("categoryName", displayCategory);

        // Add quiz type and additional data for Boot Quiz
        if (from != null && from.equals("QuizBootFragment")) {
            resultIntent.putExtra("quizType", "boot");
            resultIntent.putExtra("quizId", quizId);
            resultIntent.putExtra("subject", subject);
        } else {
            resultIntent.putExtra("quizType", "category");
        }

        resultIntent.putExtra("totalQuestions", quizList.size());
        resultIntent.putExtra("correctAnswers", correctAnswers);
        resultIntent.putExtra("wrongAnswers", wrongAnswers);
        resultIntent.putStringArrayListExtra("correctQuestionIds", new ArrayList<>(correctQuestionIds));
        resultIntent.putStringArrayListExtra("wrongQuestionIds", new ArrayList<>(wrongQuestionIds));

        // Convert wrong questions map to lists
        ArrayList<String> wrongQuestionsList = new ArrayList<>(wrongQuestionsMap.keySet());
        ArrayList<String> correctAnswersList = new ArrayList<>(wrongQuestionsMap.values());
        resultIntent.putStringArrayListExtra("wrongQuestions", wrongQuestionsList);
        resultIntent.putStringArrayListExtra("correctAnswersForWrong", correctAnswersList);

        startActivity(resultIntent);
        finish();
    }

    private void showError(String message) {
        hideLoadingState();
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        new AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void cleanupResources() {
        // Clean up timers and handlers to prevent memory leaks
        if (questionTimer != null) {
            questionTimer.cancel();
            questionTimer = null;
        }

        if (nextQuestionHandler != null) {
            nextQuestionHandler.removeCallbacksAndMessages(null);
        }

        isQuizActive = false;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        showExitConfirmDialog();
    }
}