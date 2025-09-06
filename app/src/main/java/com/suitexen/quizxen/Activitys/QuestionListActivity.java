package com.suitexen.quizxen.Activitys;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.suitexen.quizxen.Adapters.QuestionListAdapter;
import com.suitexen.quizxen.Models.Question;
import com.suitexen.quizxen.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionListActivity extends AppCompatActivity {

    private static final String TAG = "QuestionListActivity";

    private RecyclerView questionListRecyclerView;
    private QuestionListAdapter questionListAdapter;
    private List<Question> questionList;

    private TextView toolbarTitle;
    private ImageView backButton;

    // Firebase
    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private String currentUserId;

    // Intent data
    private String subject;
    private String difficulty;
    private String language;
    private int questionCount;
    private String quizId;
    private String from;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_question_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        from = getIntent().getStringExtra("from");

        initViews();
        initFirebase();
        getIntentData();
        setupRecyclerView();
        setupClickListeners();


        // Check if coming from Favourites
        if (from != null && from.equals("Favourites")) {
            QuestionListAdapter.staticFrom = "Favourites";  // Change this line
            loadFavoriteQuestions();
        } else {
            loadQuestions();
        }
    }



    private void initViews() {
        questionListRecyclerView = findViewById(R.id.question_list_recycler_view);
        toolbarTitle = findViewById(R.id.toolbar_title);
        backButton = findViewById(R.id.backButton);
    }

    private void initFirebase() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            currentUserId = firebaseAuth.getCurrentUser().getUid();
        } else {
            Log.e(TAG, "User not authenticated");
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
    }

    private void getIntentData() {
        subject = getIntent().getStringExtra("subject");
        difficulty = getIntent().getStringExtra("difficulty");
        language = getIntent().getStringExtra("language");
        questionCount = getIntent().getIntExtra("questionCount", 0);
        quizId = getIntent().getStringExtra("quizId");
        from = getIntent().getStringExtra("from");

        // Set toolbar title
        if (from != null && from.equals("Favourites")) {
            toolbarTitle.setText("Favorite Questions");
        } else if (subject != null && !subject.isEmpty()) {
            toolbarTitle.setText(subject);
        } else {
            toolbarTitle.setText("Quiz Questions");
        }

        Log.d(TAG, "Intent data - Subject: " + subject + ", QuizId: " + quizId + ", From: " + from);
    }

    private void setupRecyclerView() {
        questionList = new ArrayList<>();
        // Check if this is favorite view
        boolean isFavoriteView = (from != null && from.equals("Favourites"));
        questionListAdapter = new QuestionListAdapter(questionList, this, isFavoriteView);

        // Set additional data for remove functionality
        questionListAdapter.setAdditionalData(subject, quizId, from);

        questionListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        questionListRecyclerView.setAdapter(questionListAdapter);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void loadQuestions() {
        if (currentUserId == null || quizId == null) {
            Log.e(TAG, "Cannot load questions - missing user ID or quiz ID");
            Toast.makeText(this, "Error loading questions", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Loading questions for quiz: " + quizId);

        firestore.collection("Users")
                .document(currentUserId)
                .collection("GeneratedQuiz")
                .document(quizId)
                .collection("Questions")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    questionList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Log.d(TAG, "No questions found for quiz: " + quizId);
                        Toast.makeText(this, "No questions found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            Question question = new Question();
                            question.setQuestionId(document.getId());
                            question.setQuestion(document.getString("question"));
                            question.setOptionA(document.getString("optionA"));
                            question.setOptionB(document.getString("optionB"));
                            question.setOptionC(document.getString("optionC"));
                            question.setOptionD(document.getString("optionD"));
                            question.setCorrectAnswer(document.getString("correctAnswer"));

                            // Get question number, default to 0 if not found
                            Long questionNumber = document.getLong("questionNumber");
                            question.setQuestionNumber(questionNumber != null ? questionNumber.intValue() : 0);

                            questionList.add(question);

                            Log.d(TAG, "Loaded question: " + question.getQuestion());

                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing question document: " + document.getId(), e);
                        }
                    }

                    // Sort questions by question number
                    Collections.sort(questionList, (q1, q2) ->
                            Integer.compare(q1.getQuestionNumber(), q2.getQuestionNumber()));

                    questionListAdapter.notifyDataSetChanged();

                    Log.d(TAG, "Successfully loaded " + questionList.size() + " questions");

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading questions from Firestore", e);
                    Toast.makeText(this, "Failed to load questions", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadFavoriteQuestions() {
        if (currentUserId == null) {
            Log.e(TAG, "Cannot load favorite questions - missing user ID");
            Toast.makeText(this, "Error loading favorite questions", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Loading favorite questions for user: " + currentUserId);

        firestore.collection("Users")
                .document(currentUserId)
                .collection("FavoritQuestions")
                .orderBy("addedTime", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    questionList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Log.d(TAG, "No favorite questions found");
                        Toast.makeText(this, "No favorite questions found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int totalFavorites = queryDocumentSnapshots.size();
                    int[] processedCount = {0}; // Use array to modify in inner class

                    for (QueryDocumentSnapshot favoriteDoc : queryDocumentSnapshots) {
                        try {
                            String questionCategory = favoriteDoc.getString("questionCategory");
                            String questionId = favoriteDoc.getString("questionId");
                            String quizType = favoriteDoc.getString("quizType");

                            Log.d(TAG, "Processing favorite - Category: " + questionCategory +
                                    ", QuestionId: " + questionId + ", QuizType: " + quizType);

                            if (questionCategory != null && questionId != null && quizType != null) {
                                if (quizType.equals("boot")) {
                                    // For boot type, load from GeneratedQuiz collection
                                    loadBootTypeQuestion(questionCategory, questionId, processedCount, totalFavorites);
                                } else if (quizType.equals("category")) {
                                    // For category type, load from category collection (following AutomationActivity pattern)
                                    loadCategoryTypeQuestion(questionCategory, questionId, processedCount, totalFavorites);
                                }
                            } else {
                                Log.e(TAG, "Invalid favorite question data: " + favoriteDoc.getId());
                                checkProcessingComplete(processedCount, totalFavorites);
                            }

                        } catch (Exception e) {
                            Log.e(TAG, "Error processing favorite question: " + favoriteDoc.getId(), e);
                            checkProcessingComplete(processedCount, totalFavorites);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading favorite questions", e);
                    Toast.makeText(this, "Failed to load favorite questions", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadBootTypeQuestion(String questionCategory, String questionId, int[] processedCount, int totalCount) {
        // For boot type, questionCategory is the quizId
        firestore.collection("Users")
                .document(currentUserId)
                .collection("GeneratedQuiz")
                .document(questionCategory) // questionCategory contains the quizId for boot type
                .collection("Questions")
                .document(questionId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    processedCount[0]++;

                    if (documentSnapshot.exists()) {
                        try {
                            Question question = new Question();
                            question.setQuestionId(documentSnapshot.getId());
                            question.setQuestion(documentSnapshot.getString("question"));
                            question.setOptionA(documentSnapshot.getString("optionA"));
                            question.setOptionB(documentSnapshot.getString("optionB"));
                            question.setOptionC(documentSnapshot.getString("optionC"));
                            question.setOptionD(documentSnapshot.getString("optionD"));
                            question.setCorrectAnswer(documentSnapshot.getString("correctAnswer"));

                            // Get question number, default to questionList size + 1
                            Long questionNumber = documentSnapshot.getLong("questionNumber");
                            question.setQuestionNumber(questionNumber != null ? questionNumber.intValue() : (questionList.size() + 1));

                            questionList.add(question);

                            Log.d(TAG, "Loaded boot type favorite question: " + question.getQuestion());

                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing boot type question: " + questionId, e);
                        }
                    } else {
                        Log.w(TAG, "Boot type question not found: " + questionId + " in quiz: " + questionCategory);
                    }

                    checkProcessingComplete(processedCount, totalCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading boot type question: " + questionId, e);
                    processedCount[0]++;
                    checkProcessingComplete(processedCount, totalCount);
                });
    }

    private void loadCategoryTypeQuestion(String questionCategory, String questionId, int[] processedCount, int totalCount) {
        // For category type, following AutomationActivity pattern
        firestore.collection("CategoryQuizzes")
                .document(questionCategory)
                .collection("Questions")
                .document(questionId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    processedCount[0]++;

                    if (documentSnapshot.exists()) {
                        try {
                            Question question = new Question();
                            question.setQuestionId(documentSnapshot.getId());
                            question.setQuestion(documentSnapshot.getString("question"));
                            question.setOptionA(documentSnapshot.getString("optionA"));
                            question.setOptionB(documentSnapshot.getString("optionB"));
                            question.setOptionC(documentSnapshot.getString("optionC"));
                            question.setOptionD(documentSnapshot.getString("optionD"));
                            question.setCorrectAnswer(documentSnapshot.getString("correctAnswer"));

                            // For category type, set question number based on current list size
                            question.setQuestionNumber(questionList.size() + 1);

                            questionList.add(question);

                            Log.d(TAG, "Loaded category type favorite question: " + question.getQuestion());

                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing category type question: " + questionId, e);
                        }
                    } else {
                        Log.w(TAG, "Category type question not found: " + questionId + " in category: " + questionCategory);
                    }

                    checkProcessingComplete(processedCount, totalCount);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading category type question: " + questionId, e);
                    processedCount[0]++;
                    checkProcessingComplete(processedCount, totalCount);
                });
    }

    private void checkProcessingComplete(int[] processedCount, int totalCount) {
        if (processedCount[0] >= totalCount) {
            // All favorite questions processed
            Log.d(TAG, "All favorite questions processed. Total loaded: " + questionList.size());

            // Sort questions by question number if needed
            Collections.sort(questionList, (q1, q2) ->
                    Integer.compare(q1.getQuestionNumber(), q2.getQuestionNumber()));

            questionListAdapter.notifyDataSetChanged();

            if (questionList.isEmpty()) {
                Toast.makeText(this, "No favorite questions available", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Loaded " + questionList.size() + " favorite questions", Toast.LENGTH_SHORT).show();
            }
        }
    }
}