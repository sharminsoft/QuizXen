package com.suitexen.quizxen.Activitys;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.utils.AnimationVictory;
import com.suitexen.quizxen.utils.FirebaseImpliment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {

    // UI Components
    private ImageView backButton;
    private TextView titleText;
    private TextView resultText;
    private TextView pointText;
    private TextView percentageText;
    private ProgressBar circularProgressBar;
    private TextView totalQuestionText;
    private TextView totalQuestionValue;
    private TextView meritPositionText;
    private TextView meritPositionValue;
    private TextView timeText;
    private TextView timeValue;
    private TextView correctAnswerText;
    private TextView correctAnswerValue;
    private TextView notAttemptedText;
    private TextView notAttemptedValue;
    private TextView wrongAnswerText;
    private TextView wrongAnswerValue;
    private CardView correctAnswerCard;
    private CardView wrongAnswerCard;
    Button backToHomeButton;
    ImageView menuMoreButton;

    // Data from Intent
    private String categoryName, quizType, quizId, subject;
    private int totalQuestions;
    private int correctAnswers;
    private int wrongAnswers;
    private ArrayList<String> correctQuestionIds;
    private ArrayList<String> wrongQuestionIds;
    private ArrayList<String> wrongQuestions;
    private ArrayList<String> correctAnswersForWrong;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // MediaPlayer for sound effects
    private MediaPlayer mediaPlayer;
    AnimationVictory animationVictory;
    FirebaseImpliment firebaseImpliment;


    private static final String TAG = "ResultActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        // Initialize AnimationVictory
        animationVictory = new AnimationVictory(this);
        firebaseImpliment = new FirebaseImpliment(this);

        // Get data from Intent
        getIntentData();

        // Initialize UI components
        initViews();

        // Set up the UI with data
        setupUI();

        // Set click listeners
        setClickListeners();

        // Update LeaderBoard Details
        updateLeaderBoardDetails();

        // Save current quiz to history - এই line add করুন
        saveCurrentQuizToHistory();

        // Play sound effect based on performance
        playResultSound();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            categoryName = intent.getStringExtra("categoryName");
            quizType = intent.getStringExtra("quizType"); // "boot" or "category"
            quizId = intent.getStringExtra("quizId");
            subject = intent.getStringExtra("subject");
            totalQuestions = intent.getIntExtra("totalQuestions", 0);
            correctAnswers = intent.getIntExtra("correctAnswers", 0);
            wrongAnswers = intent.getIntExtra("wrongAnswers", 0);
            correctQuestionIds = intent.getStringArrayListExtra("correctQuestionIds");
            wrongQuestionIds = intent.getStringArrayListExtra("wrongQuestionIds");
            wrongQuestions = intent.getStringArrayListExtra("wrongQuestions");
            correctAnswersForWrong = intent.getStringArrayListExtra("correctAnswersForWrong");

            // Initialize lists if null
            if (correctQuestionIds == null) correctQuestionIds = new ArrayList<>();
            if (wrongQuestionIds == null) wrongQuestionIds = new ArrayList<>();
            if (wrongQuestions == null) wrongQuestions = new ArrayList<>();
            if (correctAnswersForWrong == null) correctAnswersForWrong = new ArrayList<>();
        }
    }

    private void initViews() {
        backToHomeButton = findViewById(R.id.backToHomeButton);
        menuMoreButton = findViewById(R.id.menuMoreButton);
        backButton = findViewById(R.id.backButton);
        titleText = findViewById(R.id.titleText);
        resultText = findViewById(R.id.resultText);
        pointText = findViewById(R.id.pointText);
        percentageText = findViewById(R.id.percentageText);
        circularProgressBar = findViewById(R.id.circularProgressBar);
        totalQuestionText = findViewById(R.id.totalQuestionText);
        totalQuestionValue = findViewById(R.id.totalQuestionValue);
        meritPositionText = findViewById(R.id.meritPositionText);
        meritPositionValue = findViewById(R.id.meritPositionValue);
        timeText = findViewById(R.id.timeText);
        timeValue = findViewById(R.id.timeValue);
        correctAnswerText = findViewById(R.id.correctAnswerText);
        correctAnswerValue = findViewById(R.id.correctAnswerValue);
        notAttemptedText = findViewById(R.id.notAttemptedText);
        notAttemptedValue = findViewById(R.id.notAttemptedValue);
        wrongAnswerText = findViewById(R.id.wrongAnswerText);
        wrongAnswerValue = findViewById(R.id.wrongAnswerValue);
        correctAnswerCard = findViewById(R.id.correctAnswerCard);
        wrongAnswerCard = findViewById(R.id.wrongAnswerCard);
    }

    private void setupUI() {
        // Set title
        titleText.setText("Quiz Completed");

        // Set result text
        resultText.setText("You have completed Exam");

        // Calculate marks and percentage
        int totalMarks = correctAnswers;
        int percentage = totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0;

        pointText.setText(String.valueOf(totalMarks));
        percentageText.setText(percentage + "%");

        // Set up circular progress with animation
        setupCircularProgress(percentage);

        // Set total questions
        totalQuestionValue.setText(String.valueOf(totalQuestions));

        // Calculate merit position
        String meritPosition = calculateMeritPosition(percentage);
        meritPositionValue.setText(meritPosition);

        // Set time (you might want to pass actual time from previous activity)
        timeValue.setText("5m"); // Default or calculate from actual time

        // Set correct answers
        correctAnswerValue.setText(String.valueOf(correctAnswers));

        // Calculate not attempted (assuming all questions were attempted)
        int notAttempted = totalQuestions - (correctAnswers + wrongAnswers);
        notAttemptedValue.setText(String.valueOf(notAttempted));

        // Set wrong answers
        wrongAnswerValue.setText(String.valueOf(wrongAnswers));

        // Show summary message
        showResultMessage(percentage);
    }

    private void setupCircularProgress(int percentage) {
        // Set initial progress to 0
        circularProgressBar.setProgress(0);

        // Create animation for progress bar
        ObjectAnimator progressAnimator = ObjectAnimator.ofInt(circularProgressBar, "progress", 0, percentage);
        progressAnimator.setDuration(2000); // 2 seconds animation
        progressAnimator.setInterpolator(new DecelerateInterpolator());

        // Start animation after a short delay
        new Handler().postDelayed(() -> {
            progressAnimator.start();
        }, 500);
    }


    private void playResultSound() {
        try {
            int percentage = totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0;

            // Release any existing MediaPlayer
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }

            if (percentage >= 40) {
                // Victory/Success sound for 40% or above
                mediaPlayer = MediaPlayer.create(this, R.raw.victory_sound); // You need to add this sound file
                if (mediaPlayer == null) {
                    // Fallback to system sounds or create a default success sound
                    Log.w(TAG, "Victory sound file not found, using system sound");

                }

                // Show victory animation
                animationVictory.showVictoryAnimation();

            } else {
                // Failure sound for below 40%
                mediaPlayer = MediaPlayer.create(this, R.raw.failure_sound); // You need to add this sound file
                if (mediaPlayer == null) {
                    // Fallback to system sounds
                    Log.w(TAG, "Failure sound file not found, using system sound");

                }
            }

            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });

                mediaPlayer.start();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error playing sound: " + e.getMessage());
        }
    }

    private String calculateMeritPosition(int percentage) {
        if (percentage >= 90) return "01";
        else if (percentage >= 80) return "02";
        else if (percentage >= 70) return "03";
        else if (percentage >= 60) return "04";
        else return "05";
    }

    private void showResultMessage(int percentage) {
        String message;
        if (percentage >= 80) {
            message = "Excellent! You performed very well!";
        } else if (percentage >= 60) {
            message = "Good job! Keep practicing to improve!";
        } else if (percentage >= 40) {
            message = "Not bad! You can do better with more practice!";
        } else {
            message = "Keep studying and try again!";
        }

        resultText.setText(message);
    }

    private void setClickListeners() {
        backButton.setOnClickListener(v -> finish());

        correctAnswerCard.setOnClickListener(v -> {
            if (correctQuestionIds != null && !correctQuestionIds.isEmpty()) {
                showQuestionsBottomSheet("Correct Answers", correctQuestionIds, true);
            } else {
                Toast.makeText(this, "No correct answers to show", Toast.LENGTH_SHORT).show();
            }
        });

        wrongAnswerCard.setOnClickListener(v -> {
            if (wrongQuestionIds != null && !wrongQuestionIds.isEmpty()) {
                showQuestionsBottomSheet("Wrong Answers", wrongQuestionIds, false);
            } else {
                Toast.makeText(this, "No wrong answers to show", Toast.LENGTH_SHORT).show();
            }
        });

        backToHomeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ResultActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    // New method to update LeaderBoard Details
    private void updateLeaderBoardDetails() {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        DocumentReference leaderBoardRef = db.collection("Users")
                .document(userId)
                .collection("LeaderBoardDetails")
                .document("userStats");

        // Use a transaction to ensure atomic updates
        db.runTransaction(new Transaction.Function<Void>() {
            @Override
            public Void apply(Transaction transaction) {
                DocumentSnapshot snapshot = null;
                try {
                    snapshot = transaction.get(leaderBoardRef);
                } catch (FirebaseFirestoreException e) {
                    throw new RuntimeException(e);
                }

                if (snapshot.exists()) {
                    // Document exists, update existing values
                    Long currentTotalPoints = snapshot.getLong("totalPoints");
                    Long currentTotalCorrectAnswers = snapshot.getLong("TotalCurrectAnsr");
                    Long currentTotalQuizzes = snapshot.getLong("TotalNumberOfPlayingQuiz");

                    // Calculate new values
                    long newTotalPoints = (currentTotalPoints != null ? currentTotalPoints : 0) + correctAnswers;
                    long newTotalCorrectAnswers = (currentTotalCorrectAnswers != null ? currentTotalCorrectAnswers : 0) + correctAnswers;
                    long newTotalQuizzes = (currentTotalQuizzes != null ? currentTotalQuizzes : 0) + 1;

                    // Update the document
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("totalPoints", newTotalPoints);
                    updates.put("TotalCurrectAnsr", newTotalCorrectAnswers);
                    updates.put("TotalNumberOfPlayingQuiz", newTotalQuizzes);
                    updates.put("Level", calculateRanking(newTotalPoints));
                    updates.put("lastUpdated", FieldValue.serverTimestamp());

                    transaction.update(leaderBoardRef, updates);
                } else {
                    // Document doesn't exist, create new one
                    Map<String, Object> leaderBoardData = new HashMap<>();
                    leaderBoardData.put("totalPoints", (long) correctAnswers);
                    leaderBoardData.put("TotalCurrectAnsr", (long) correctAnswers);
                    leaderBoardData.put("TotalNumberOfPlayingQuiz", 1L);
                    leaderBoardData.put("Level", calculateRanking(correctAnswers));
                    leaderBoardData.put("userId", userId);
                    leaderBoardData.put("createdAt", FieldValue.serverTimestamp());
                    leaderBoardData.put("lastUpdated", FieldValue.serverTimestamp());

                    transaction.set(leaderBoardRef, leaderBoardData);
                }

                return null;
            }
        }).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                Log.d(TAG, "LeaderBoard details updated successfully");
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, "Error updating LeaderBoard details", e);
                Toast.makeText(ResultActivity.this, "Failed to update stats: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to calculate ranking based on total points
    private String calculateRanking(long totalPoints) {
        if (totalPoints >= 5000) return "Master";
        else if (totalPoints >= 3000) return "Expert";
        else if (totalPoints >= 1500) return "Advanced";
        else if (totalPoints >= 200) return "Intermediate";
        else if (totalPoints >= 50) return "Beginner";
        else return "Novice";
    }

    private void showQuestionsBottomSheet(String title, ArrayList<String> questionIds, boolean isCorrect) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_questions, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        TextView titleTextView = bottomSheetView.findViewById(R.id.bottomSheetTitle);
        RecyclerView recyclerView = bottomSheetView.findViewById(R.id.questionsRecyclerView);
        TextView closeButton = bottomSheetView.findViewById(R.id.closeButton);

        titleTextView.setText(title);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Show loading or fetch questions based on quiz type
        if (quizType != null && quizType.equals("boot")) {
            fetchBootQuizQuestionsFromFirestore(questionIds, isCorrect, recyclerView);
        } else {
            fetchCategoryQuestionsFromFirestore(questionIds, isCorrect, recyclerView);
        }

        closeButton.setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.show();
    }

    // Update these methods in your ResultActivity class:

    private void fetchBootQuizQuestionsFromFirestore(ArrayList<String> questionIds, boolean isCorrect, RecyclerView recyclerView) {
        String userId = mAuth.getCurrentUser().getUid();

        if (userId == null) {
            Toast.makeText(this, "User not authenticated!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quizId == null) {
            Toast.makeText(this, "Quiz ID not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        List<QuestionModel> questions = new ArrayList<>();

        for (int i = 0; i < questionIds.size(); i++) {
            String questionId = questionIds.get(i);
            int finalI = i;

            db.collection("Users")
                    .document(userId)
                    .collection("GeneratedQuiz")
                    .document(quizId)
                    .collection("Questions")
                    .document(questionId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            QuestionModel question = new QuestionModel();
                            question.setQuestion(documentSnapshot.getString("question"));
                            question.setOptionA(documentSnapshot.getString("optionA"));
                            question.setOptionB(documentSnapshot.getString("optionB"));
                            question.setOptionC(documentSnapshot.getString("optionC"));
                            question.setOptionD(documentSnapshot.getString("optionD"));
                            question.setCorrectAnswer(documentSnapshot.getString("correctAnswer"));
                            question.setQuestionId(questionId);

                            // For wrong answers, set the user's wrong answer
                            if (!isCorrect && correctAnswersForWrong != null && finalI < correctAnswersForWrong.size()) {
                                question.setUserAnswer(correctAnswersForWrong.get(finalI));
                            }

                            questions.add(question);

                            // Update adapter when all questions are loaded
                            // MODIFIED: Use quizId instead of categoryName for boot quizzes
                            if (questions.size() == questionIds.size()) {
                                QuestionAdapter adapter = new QuestionAdapter(questions, isCorrect, firebaseImpliment, quizId, quizType);
                                recyclerView.setAdapter(adapter);
                            }
                        } else {
                            Toast.makeText(ResultActivity.this, "Question not found: " + questionId, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load boot quiz question: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void fetchCategoryQuestionsFromFirestore(ArrayList<String> questionIds, boolean isCorrect, RecyclerView recyclerView) {
        List<QuestionModel> questions = new ArrayList<>();

        for (int i = 0; i < questionIds.size(); i++) {
            String questionId = questionIds.get(i);
            int finalI = i;

            db.collection("CategoryQuizzes")
                    .document(categoryName)
                    .collection("Questions")
                    .document(questionId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            QuestionModel question = new QuestionModel();
                            question.setQuestion(documentSnapshot.getString("question"));
                            question.setOptionA(documentSnapshot.getString("optionA"));
                            question.setOptionB(documentSnapshot.getString("optionB"));
                            question.setOptionC(documentSnapshot.getString("optionC"));
                            question.setOptionD(documentSnapshot.getString("optionD"));
                            question.setCorrectAnswer(documentSnapshot.getString("correctAnswer"));
                            question.setQuestionId(questionId);

                            // For wrong answers, set the user's wrong answer
                            if (!isCorrect && correctAnswersForWrong != null && finalI < correctAnswersForWrong.size()) {
                                question.setUserAnswer(correctAnswersForWrong.get(finalI));
                            }

                            questions.add(question);

                            // Update adapter when all questions are loaded
                            // Update adapter when all questions are loaded
                            if (questions.size() == questionIds.size()) {
                                QuestionAdapter adapter = new QuestionAdapter(questions, isCorrect, firebaseImpliment, categoryName, quizType);
                                recyclerView.setAdapter(adapter);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load category question: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Release MediaPlayer resources
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    // Question Model Class
    public static class QuestionModel {
        private String question;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private String correctAnswer;
        private String userAnswer;
        private String questionId;

        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }

        public String getOptionA() { return optionA; }
        public void setOptionA(String optionA) { this.optionA = optionA; }

        public String getOptionB() { return optionB; }
        public void setOptionB(String optionB) { this.optionB = optionB; }

        public String getOptionC() { return optionC; }
        public void setOptionC(String optionC) { this.optionC = optionC; }

        public String getOptionD() { return optionD; }
        public void setOptionD(String optionD) { this.optionD = optionD; }

        public String getCorrectAnswer() { return correctAnswer; }
        public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

        public String getUserAnswer() { return userAnswer; }
        public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }

        public String getQuestionId() { return questionId; }
        public void setQuestionId(String questionId) { this.questionId = questionId; }
    }

    // RecyclerView Adapter
    // Update the QuestionAdapter class in ResultActivity
    public static class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.QuestionViewHolder> {
        private List<QuestionModel> questions;
        private boolean isCorrect;
        private FirebaseImpliment firebaseImpliment;
        private String categoryName;
        private String quizType; // Add this field

        public QuestionAdapter(List<QuestionModel> questions, boolean isCorrect, FirebaseImpliment firebaseImpliment, String categoryName, String quizType) {
            this.questions = questions;
            this.isCorrect = isCorrect;
            this.firebaseImpliment = firebaseImpliment;
            this.categoryName = categoryName;
            this.quizType = quizType; // Add this field
        }

        @NonNull
        @Override
        public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question_result, parent, false);
            return new QuestionViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
            QuestionModel question = questions.get(position);
            holder.bind(question, isCorrect, firebaseImpliment, categoryName, quizType);
        }

        @Override
        public int getItemCount() {
            return questions.size();
        }

        public static class QuestionViewHolder extends RecyclerView.ViewHolder {
            private TextView questionText;
            private TextView optionA, optionB, optionC, optionD;
            private View correctIndicator;
            private ImageView favoriteButton;

            public QuestionViewHolder(@NonNull View itemView) {
                super(itemView);
                questionText = itemView.findViewById(R.id.questionText);
                optionA = itemView.findViewById(R.id.optionA);
                optionB = itemView.findViewById(R.id.optionB);
                optionC = itemView.findViewById(R.id.optionC);
                optionD = itemView.findViewById(R.id.optionD);
                correctIndicator = itemView.findViewById(R.id.correctIndicator);
                favoriteButton = itemView.findViewById(R.id.favoriteButton);
            }

            public void bind(QuestionModel question, boolean isCorrect, FirebaseImpliment firebaseImpliment, String categoryName, String quizType) {
                questionText.setText(question.getQuestion());
                optionA.setText("A. " + question.getOptionA());
                optionB.setText("B. " + question.getOptionB());
                optionC.setText("C. " + question.getOptionC());
                optionD.setText("D. " + question.getOptionD());

                // Reset options background
                resetOptionsBackground();

                if (isCorrect) {
                    // For correct answers, highlight only the correct answer
                    highlightCorrectAnswer(question.getCorrectAnswer());
                    correctIndicator.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_green_light));
                } else {
                    // For wrong answers, highlight both user's wrong answer and correct answer
                    highlightCorrectAnswer(question.getCorrectAnswer());
                    if (question.getUserAnswer() != null) {
                        highlightWrongAnswer(question.getUserAnswer());
                    }
                    correctIndicator.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_light));
                }

                // Set up favorite button functionality with quizType parameter
                setupFavoriteButton(question, firebaseImpliment, categoryName, quizType);
            }


            // COMPLETE FIXED setupFavoriteButton method:
            private void setupFavoriteButton(QuestionModel question, FirebaseImpliment firebaseImpliment, String categoryName, String quizType) {
                // MODIFIED: Determine the correct identifier based on quiz type
                String categoryIdentifier = quizType.equals("boot") ? categoryName : categoryName; // categoryName will be quizId for boot type

                // Check if question is already in favorites and update UI accordingly
                firebaseImpliment.checkIfQuestionExists(categoryIdentifier, question.getQuestionId(), quizType, new FirebaseImpliment.OnQuestionExistsCallback() {
                    @Override
                    public void onResult(boolean exists) {
                        // Update UI on main thread
                        favoriteButton.post(() -> {
                            if (exists) {
                                favoriteButton.setImageResource(R.drawable.ic_favorite_fill);
                            } else {
                                favoriteButton.setImageResource(R.drawable.ic_favorite_border);
                            }
                        });
                    }
                });

                // Set click listener for favorite button
                favoriteButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Check current state and toggle
                        firebaseImpliment.checkIfQuestionExists(categoryIdentifier, question.getQuestionId(), quizType, new FirebaseImpliment.OnQuestionExistsCallback() {
                            @Override
                            public void onResult(boolean exists) {
                                if (exists) {
                                    // Remove from favorites
                                    firebaseImpliment.removeFromFavorites(categoryIdentifier, question.getQuestionId(), quizType, new FirebaseImpliment.OnFavoriteOperationComplete() {
                                        @Override
                                        public void onSuccess() {
                                            favoriteButton.post(() -> {
                                                favoriteButton.setImageResource(R.drawable.ic_favorite_border);
                                            });
                                        }

                                        @Override
                                        public void onFailure(String error) {
                                            Log.e("FavoriteButton", "Failed to remove from favorites: " + error);
                                        }
                                    });
                                } else {
                                    // Add to favorites
                                    firebaseImpliment.addToFavorites(categoryIdentifier, question.getQuestionId(), quizType, new FirebaseImpliment.OnFavoriteOperationComplete() {
                                        @Override
                                        public void onSuccess() {
                                            favoriteButton.post(() -> {
                                                favoriteButton.setImageResource(R.drawable.ic_favorite_fill);
                                            });
                                        }

                                        @Override
                                        public void onFailure(String error) {
                                            Log.e("FavoriteButton", "Failed to add to favorites: " + error);
                                        }
                                    });
                                }
                            }
                        });
                    }
                });
            }

            private void resetOptionsBackground() {
                int defaultColor = itemView.getContext().getResources().getColor(android.R.color.transparent);
                int defaultTextColor = itemView.getContext().getResources().getColor(android.R.color.black);

                optionA.setBackgroundColor(defaultColor);
                optionB.setBackgroundColor(defaultColor);
                optionC.setBackgroundColor(defaultColor);
                optionD.setBackgroundColor(defaultColor);

                optionA.setTextColor(defaultTextColor);
                optionB.setTextColor(defaultTextColor);
                optionC.setTextColor(defaultTextColor);
                optionD.setTextColor(defaultTextColor);
            }

            private void highlightCorrectAnswer(String correctAnswer) {
                int correctColor = itemView.getContext().getResources().getColor(android.R.color.holo_green_light);

                switch (correctAnswer) {
                    case "A":
                        optionA.setBackgroundColor(correctColor);
                        optionA.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "B":
                        optionB.setBackgroundColor(correctColor);
                        optionB.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "C":
                        optionC.setBackgroundColor(correctColor);
                        optionC.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "D":
                        optionD.setBackgroundColor(correctColor);
                        optionD.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                }
            }

            private void highlightWrongAnswer(String wrongAnswer) {
                int wrongColor = itemView.getContext().getResources().getColor(android.R.color.holo_red_light);

                switch (wrongAnswer) {
                    case "A":
                        optionA.setBackgroundColor(wrongColor);
                        optionA.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "B":
                        optionB.setBackgroundColor(wrongColor);
                        optionB.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "C":
                        optionC.setBackgroundColor(wrongColor);
                        optionC.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                    case "D":
                        optionD.setBackgroundColor(wrongColor);
                        optionD.setTextColor(itemView.getContext().getResources().getColor(android.R.color.white));
                        break;
                }
            }
        }
    }//------------



    // =====================================
// ResultActivity এ এই method call করুন
// =====================================
    /**
     * ResultActivity এর onCreate method এ updateLeaderBoardDetails() এর পরে এই method call করুন
     */
    private void saveCurrentQuizToHistory() {
        Map<String, Object> quizHistoryData = new HashMap<>();

        // Common data for both quiz types
        quizHistoryData.put("quizType", quizType); // "boot" or "category"
        quizHistoryData.put("totalQuestions", totalQuestions);
        quizHistoryData.put("correctAnswers", correctAnswers);
        quizHistoryData.put("wrongAnswers", wrongAnswers);
        quizHistoryData.put("percentage", totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0);
        quizHistoryData.put("totalMarks", correctAnswers);

        // Quiz type specific data
        if (quizType != null && quizType.equals("boot")) {
            quizHistoryData.put("quizId", quizId);
            quizHistoryData.put("subject", subject);
            quizHistoryData.put("quizTitle", "Boot Quiz - " + (subject != null ? subject : "General"));
        } else {
            quizHistoryData.put("categoryName", categoryName);
            quizHistoryData.put("quizTitle", "Category Quiz - " + (categoryName != null ? categoryName : "General"));
        }

        // Additional data
        quizHistoryData.put("meritPosition", calculateMeritPosition(totalQuestions > 0 ? (correctAnswers * 100) / totalQuestions : 0));
        quizHistoryData.put("notAttempted", totalQuestions - (correctAnswers + wrongAnswers));

        // ============= NEW: Add Question IDs for future reference =============
        if (correctQuestionIds != null && !correctQuestionIds.isEmpty()) {
            quizHistoryData.put("correctQuestionIds", correctQuestionIds);
        }

        if (wrongQuestionIds != null && !wrongQuestionIds.isEmpty()) {
            quizHistoryData.put("wrongQuestionIds", wrongQuestionIds);
        }

        // Store wrong questions and their correct answers for reference
        if (wrongQuestions != null && !wrongQuestions.isEmpty()) {
            quizHistoryData.put("wrongQuestions", wrongQuestions);
        }

        if (correctAnswersForWrong != null && !correctAnswersForWrong.isEmpty()) {
            quizHistoryData.put("correctAnswersForWrong", correctAnswersForWrong);
        }

        // For easier querying, store total question IDs
        ArrayList<String> allQuestionIds = new ArrayList<>();
        if (correctQuestionIds != null) {
            allQuestionIds.addAll(correctQuestionIds);
        }
        if (wrongQuestionIds != null) {
            allQuestionIds.addAll(wrongQuestionIds);
        }
        if (!allQuestionIds.isEmpty()) {
            quizHistoryData.put("allQuestionIds", allQuestionIds);
        }
        // =====================================================================

        // Save to history
        firebaseImpliment.saveQuizHistory(quizHistoryData, new FirebaseImpliment.OnQuizHistoryOperationComplete() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Quiz history saved successfully with question IDs");
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Failed to save quiz history: " + error);
            }
        });
    }



}