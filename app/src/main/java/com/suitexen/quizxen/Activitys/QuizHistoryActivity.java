package com.suitexen.quizxen.Activitys;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.suitexen.quizxen.Adapters.QuestionDetailsAdapter;
import com.suitexen.quizxen.Adapters.QuizHistoryAdapter;
import com.suitexen.quizxen.Models.QuestionModel;
import com.suitexen.quizxen.Models.QuizHistoryModel;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.utils.FirebaseImpliment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class QuizHistoryActivity extends AppCompatActivity implements QuizHistoryAdapter.OnHistoryItemClickListener {

    private static final String TAG = "QuizHistoryActivity";

    // UI Components
    private ImageView backButton;
    private RecyclerView historyRecyclerView;
    private ProgressBar progressBar;
    private LinearLayout emptyStateLayout;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FirebaseImpliment firebaseImpliment;

    // Data
    private List<QuizHistoryModel> quizHistoryList;
    private QuizHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        firebaseImpliment = new FirebaseImpliment(this);

        // Initialize UI
        initViews();
        setupRecyclerView();
        setClickListeners();

        // Load quiz history
        loadQuizHistory();
    }

    private void initViews() {
        backButton = findViewById(R.id.backButton);
        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
    }

    private void setupRecyclerView() {
        quizHistoryList = new ArrayList<>();
        adapter = new QuizHistoryAdapter(quizHistoryList);
        adapter.setOnHistoryItemClickListener(this);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        historyRecyclerView.setAdapter(adapter);
    }

    private void setClickListeners() {
        backButton.setOnClickListener(v -> finish());
    }

    private void loadQuizHistory() {
        showLoading(true);

        firebaseImpliment.getQuizHistory(new FirebaseImpliment.OnQuizHistoryFetchComplete() {
            @Override
            public void onSuccess(QuerySnapshot querySnapshot) {
                showLoading(false);

                if (querySnapshot.isEmpty()) {
                    showEmptyState();
                } else {
                    parseQuizHistory(querySnapshot);
                    showHistoryList();
                }
            }

            @Override
            public void onFailure(String error) {
                showLoading(false);
                Log.e(TAG, "Error loading quiz history: " + error);
                Toast.makeText(QuizHistoryActivity.this, "Failed to load quiz history", Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }

    private void parseQuizHistory(QuerySnapshot querySnapshot) {
        quizHistoryList.clear();

        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
            try {
                QuizHistoryModel historyModel = new QuizHistoryModel();

                // Basic quiz info
                historyModel.setDocumentId(document.getId());
                historyModel.setQuizType(document.getString("quizType"));
                historyModel.setQuizTitle(document.getString("quizTitle"));

                // Quiz stats
                historyModel.setTotalQuestions(document.getLong("totalQuestions") != null ?
                        document.getLong("totalQuestions").intValue() : 0);
                historyModel.setCorrectAnswers(document.getLong("correctAnswers") != null ?
                        document.getLong("correctAnswers").intValue() : 0);
                historyModel.setWrongAnswers(document.getLong("wrongAnswers") != null ?
                        document.getLong("wrongAnswers").intValue() : 0);
                historyModel.setPercentage(document.getLong("percentage") != null ?
                        document.getLong("percentage").intValue() : 0);
                historyModel.setMeritPosition(document.getString("meritPosition"));

                // Quiz specific info
                historyModel.setCategoryName(document.getString("categoryName"));
                historyModel.setQuizId(document.getString("quizId"));
                historyModel.setSubject(document.getString("subject"));

                // Question IDs for detail view
                historyModel.setCorrectQuestionIds((ArrayList<String>) document.get("correctQuestionIds"));
                historyModel.setWrongQuestionIds((ArrayList<String>) document.get("wrongQuestionIds"));
                historyModel.setAllQuestionIds((ArrayList<String>) document.get("allQuestionIds"));

                // Timestamp
                Timestamp timestamp = document.getTimestamp("completedTime");
                if (timestamp != null) {
                    historyModel.setCompletedTime(timestamp.toDate());
                }

                quizHistoryList.add(historyModel);

            } catch (Exception e) {
                Log.e(TAG, "Error parsing quiz history item: " + e.getMessage());
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        historyRecyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        emptyStateLayout.setVisibility(View.GONE);
    }

    private void showEmptyState() {
        progressBar.setVisibility(View.GONE);
        historyRecyclerView.setVisibility(View.GONE);
        emptyStateLayout.setVisibility(View.VISIBLE);
    }

    private void showHistoryList() {
        progressBar.setVisibility(View.GONE);
        historyRecyclerView.setVisibility(View.VISIBLE);
        emptyStateLayout.setVisibility(View.GONE);
    }

    @Override
    public void onHistoryItemClick(QuizHistoryModel history) {
        showQuizDetailsBottomSheet(history);
    }

    // Show quiz details in bottom sheet
    private void showQuizDetailsBottomSheet(QuizHistoryModel history) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_quiz_details, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Initialize bottom sheet views
        TextView titleTextView = bottomSheetView.findViewById(R.id.bottomSheetTitle);
        TextView closeButton = bottomSheetView.findViewById(R.id.closeButton);
        RecyclerView questionsRecyclerView = bottomSheetView.findViewById(R.id.questionsRecyclerView);

        titleTextView.setText(history.getQuizTitle() + " - Questions");
        questionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Close button listener
        closeButton.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Load and display questions
        loadQuestionsForHistory(history, questionsRecyclerView);

        bottomSheetDialog.show();
    }

    // Load questions for history detail view
    private void loadQuestionsForHistory(QuizHistoryModel history, RecyclerView recyclerView) {
        if (history.getAllQuestionIds() == null || history.getAllQuestionIds().isEmpty()) {
            Toast.makeText(this, "No questions available for this quiz", Toast.LENGTH_SHORT).show();
            return;
        }

        List<QuestionModel> questions = new ArrayList<>();
        ArrayList<String> allQuestionIds = history.getAllQuestionIds();
        AtomicInteger loadedCount = new AtomicInteger(0);

        for (String questionId : allQuestionIds) {
            // Determine if this question was answered correctly
            boolean isCorrect = history.getCorrectQuestionIds() != null &&
                    history.getCorrectQuestionIds().contains(questionId);

            if ("boot".equals(history.getQuizType())) {
                // Load from boot quiz collection
                loadBootQuizQuestionForHistory(history, questionId, questions, recyclerView,
                        allQuestionIds.size(), isCorrect, loadedCount);
            } else {
                // Load from category quiz collection
                loadCategoryQuizQuestionForHistory(history, questionId, questions, recyclerView,
                        allQuestionIds.size(), isCorrect, loadedCount);
            }
        }
    }

    private void loadBootQuizQuestionForHistory(QuizHistoryModel history, String questionId,
                                                List<QuestionModel> questions,
                                                RecyclerView recyclerView, int totalQuestions,
                                                boolean isCorrect, AtomicInteger loadedCount) {
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("Users")
                .document(userId)
                .collection("GeneratedQuiz")
                .document(history.getQuizId())
                .collection("Questions")
                .document(questionId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        QuestionModel question = createQuestionFromDocument(documentSnapshot, isCorrect);
                        if (question != null) {
                            questions.add(question);
                        }
                    }

                    // Check if all questions are loaded
                    if (loadedCount.incrementAndGet() == totalQuestions) {
                        setupQuestionRecyclerView(questions, recyclerView);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading boot quiz question: " + e.getMessage());
                    if (loadedCount.incrementAndGet() == totalQuestions) {
                        setupQuestionRecyclerView(questions, recyclerView);
                    }
                });
    }

    private void loadCategoryQuizQuestionForHistory(QuizHistoryModel history, String questionId,
                                                    List<QuestionModel> questions,
                                                    RecyclerView recyclerView, int totalQuestions,
                                                    boolean isCorrect, AtomicInteger loadedCount) {
        db.collection("CategoryQuizzes")
                .document(history.getCategoryName())
                .collection("Questions")
                .document(questionId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        QuestionModel question = createQuestionFromDocument(documentSnapshot, isCorrect);
                        if (question != null) {
                            questions.add(question);
                        }
                    }

                    // Check if all questions are loaded
                    if (loadedCount.incrementAndGet() == totalQuestions) {
                        setupQuestionRecyclerView(questions, recyclerView);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading category quiz question: " + e.getMessage());
                    if (loadedCount.incrementAndGet() == totalQuestions) {
                        setupQuestionRecyclerView(questions, recyclerView);
                    }
                });
    }

    private QuestionModel createQuestionFromDocument(DocumentSnapshot documentSnapshot, boolean isCorrect) {
        try {
            QuestionModel question = new QuestionModel();
            question.setQuestion(documentSnapshot.getString("question"));
            question.setOptionA(documentSnapshot.getString("optionA"));
            question.setOptionB(documentSnapshot.getString("optionB"));
            question.setOptionC(documentSnapshot.getString("optionC"));
            question.setOptionD(documentSnapshot.getString("optionD"));
            question.setCorrectAnswer(documentSnapshot.getString("correctAnswer"));
            question.setExplanation(documentSnapshot.getString("explanation"));
            question.setId(documentSnapshot.getId());
            question.setCorrectlyAnswered(isCorrect); // This is the key field for highlighting
            return question;
        } catch (Exception e) {
            Log.e(TAG, "Error creating question from document: " + e.getMessage());
            return null;
        }
    }

    private void setupQuestionRecyclerView(List<QuestionModel> questions, RecyclerView recyclerView) {
        QuestionDetailsAdapter adapter = new QuestionDetailsAdapter(questions);
        recyclerView.setAdapter(adapter);
    }
}