package com.suitexen.quizxen.Fragments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.format.DateUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.suitexen.quizxen.Activitys.CategorysActivity;
import com.suitexen.quizxen.Activitys.ProfileActivity;
import com.suitexen.quizxen.Activitys.QuizHistoryActivity;
import com.suitexen.quizxen.Adapters.CategoryAdapter;
import com.suitexen.quizxen.Adapters.QuestionDetailsAdapter;
import com.suitexen.quizxen.Models.CategoryModel;
import com.suitexen.quizxen.Models.QuestionModel;
import com.suitexen.quizxen.Models.QuizHistoryModel;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.utils.FirebaseImpliment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";

    private TextView tvGreetingWithName, tvSubGreeting, tvLevel, tvPoints, tvSeeMore;
    private ImageView ivUserAvatar;
    private CardView headerCard;
    private RecyclerView rvCategories;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // RecyclerView related
    private CategoryAdapter adapter;
    private List<CategoryModel> categories;

    // Quiz History related
    private RecyclerView rvQuizHistory;
    private TextView tvHistorySeeMore;
    private FirebaseImpliment firebaseImpliment;
    private List<QuizHistoryModel> quizHistoryList;
    private HomeQuizHistoryAdapter historyAdapter;

    // Shimmer and Layout
    LinearLayout mainLayout;
    ShimmerFrameLayout shimmerLayout;

    // Loading state tracking
    private boolean isUserDataLoaded = false;
    private boolean isCategoriesLoaded = false;
    private boolean isQuizHistoryLoaded = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Find views by ID
        initializeViews(view);

        // Initialize data lists
        categories = new ArrayList<>();
        quizHistoryList = new ArrayList<>();

        // Initialize FirebaseImpliment
        if (getContext() != null) {
            firebaseImpliment = new FirebaseImpliment((Activity) getContext());
        }

        // Setup RecyclerViews
        setupRecyclerView();
        setupQuizHistoryRecyclerView();

        // Set click listeners
        setupClickListeners();

        // Start shimmer and load data
        startShimmerAndLoadData();

        return view;
    }

    private void initializeViews(View view) {
        tvGreetingWithName = view.findViewById(R.id.tvGreeting);
        tvSubGreeting = view.findViewById(R.id.tvSubGreeting);
        tvLevel = view.findViewById(R.id.tvLevel);
        tvPoints = view.findViewById(R.id.tvPoints);
        ivUserAvatar = view.findViewById(R.id.ivUserAvatar);
        headerCard = view.findViewById(R.id.headerCard);
        rvCategories = view.findViewById(R.id.rvCategories);
        tvSeeMore = view.findViewById(R.id.tvSeeMore);
        rvQuizHistory = view.findViewById(R.id.rvQuizHistory);
        tvHistorySeeMore = view.findViewById(R.id.tvHistorySeeMore);
        mainLayout = view.findViewById(R.id.mainLayout);
        shimmerLayout = view.findViewById(R.id.shimmer_layout);
    }

    private void setupClickListeners() {
        tvHistorySeeMore.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), QuizHistoryActivity.class);
            startActivity(intent);
        });

        ivUserAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ProfileActivity.class);
            startActivity(intent);
        });

        tvSeeMore.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), CategorysActivity.class);
            startActivity(intent);
        });
    }

    private void startShimmerAndLoadData() {
        // Reset loading states
        isUserDataLoaded = false;
        isCategoriesLoaded = false;
        isQuizHistoryLoaded = false;

        // Show shimmer and hide main content
        showShimmer();

        // Load all data
        loadUserDetails();
        fetchCategoriesFromFirestore();
        fetchQuizHistoryFromFirestore();
    }

    private void showShimmer() {
        if (shimmerLayout != null && mainLayout != null) {
            shimmerLayout.setVisibility(View.VISIBLE);
            shimmerLayout.startShimmer();
            mainLayout.setVisibility(View.GONE);
        }
    }

    private void hideShimmer() {
        if (shimmerLayout != null && mainLayout != null) {
            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
            mainLayout.setVisibility(View.VISIBLE);
        }
    }

    private void checkAllDataLoaded() {
        // Check if all data is loaded
        if (isUserDataLoaded && isCategoriesLoaded && isQuizHistoryLoaded) {
            hideShimmer();
        }
    }

    private void setupRecyclerView() {
        if (getContext() != null) {
            rvCategories.setLayoutManager(new GridLayoutManager(getContext(), 3));
            adapter = new CategoryAdapter(categories);
            rvCategories.setAdapter(adapter);
        }
    }

    private void setupQuizHistoryRecyclerView() {
        if (getContext() != null) {
            rvQuizHistory.setLayoutManager(new LinearLayoutManager(getContext()));
            historyAdapter = new HomeQuizHistoryAdapter(quizHistoryList);
            rvQuizHistory.setAdapter(historyAdapter);
        }
    }

    private void fetchQuizHistoryFromFirestore() {
        if (firebaseImpliment == null) {
            Log.e(TAG, "FirebaseImpliment is null");
            isQuizHistoryLoaded = true;
            checkAllDataLoaded();
            return;
        }

        firebaseImpliment.getQuizHistory(new FirebaseImpliment.OnQuizHistoryFetchComplete() {
            @Override
            public void onSuccess(QuerySnapshot querySnapshot) {
                if (!querySnapshot.isEmpty()) {
                    parseQuizHistoryForHome(querySnapshot);
                } else {
                    // Hide quiz history section if no data
                    rvQuizHistory.setVisibility(View.GONE);
                    tvHistorySeeMore.setVisibility(View.GONE);
                }
                isQuizHistoryLoaded = true;
                checkAllDataLoaded();
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Error loading quiz history: " + error);
                // Hide quiz history section on error
                rvQuizHistory.setVisibility(View.GONE);
                tvHistorySeeMore.setVisibility(View.GONE);
                isQuizHistoryLoaded = true;
                checkAllDataLoaded();
            }
        });
    }

    private void parseQuizHistoryForHome(QuerySnapshot querySnapshot) {
        quizHistoryList.clear();

        int count = 0;
        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
            if (count >= 15) break; // Limit to recent 15 entries

            try {
                QuizHistoryModel historyModel = new QuizHistoryModel();

                // Basic quiz info
                historyModel.setDocumentId(document.getId());
                historyModel.setQuizType(document.getString("quizType"));
                historyModel.setQuizTitle(document.getString("quizTitle"));

                // Quiz stats with null safety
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

                // Question IDs for detail view with null safety
                historyModel.setCorrectQuestionIds((ArrayList<String>) document.get("correctQuestionIds"));
                historyModel.setWrongQuestionIds((ArrayList<String>) document.get("wrongQuestionIds"));
                historyModel.setAllQuestionIds((ArrayList<String>) document.get("allQuestionIds"));

                // Timestamp
                Timestamp timestamp = document.getTimestamp("completedTime");
                if (timestamp != null) {
                    historyModel.setCompletedTime(timestamp.toDate());
                }

                quizHistoryList.add(historyModel);
                count++;

            } catch (Exception e) {
                Log.e(TAG, "Error parsing quiz history item: " + e.getMessage());
            }
        }

        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }

        // Show or hide the RecyclerView based on data availability
        if (quizHistoryList.isEmpty()) {
            rvQuizHistory.setVisibility(View.GONE);
            tvHistorySeeMore.setVisibility(View.GONE);
        } else {
            rvQuizHistory.setVisibility(View.VISIBLE);
            tvHistorySeeMore.setVisibility(View.VISIBLE);
        }
    }

    private void fetchCategoriesFromFirestore() {
        Log.d(TAG, "Fetching categories from Firestore...");

        db.collection("Categorys")
                .limit(9)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            categories.clear();

                            int itemCount = 0;
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                if (itemCount >= 9) {
                                    break;
                                }

                                try {
                                    String categoryName = document.getString("categoryName");
                                    String totalQuestions = document.getString("totalQuestions");
                                    String imgUrl = document.getString("imgUrl");

                                    // Validate data
                                    if (categoryName == null || categoryName.isEmpty()) {
                                        categoryName = "Unknown Category";
                                    }
                                    if (totalQuestions == null || totalQuestions.isEmpty()) {
                                        totalQuestions = "0";
                                    }

                                    CategoryModel category = new CategoryModel(
                                            categoryName,
                                            totalQuestions,
                                            imgUrl != null ? imgUrl : ""
                                    );

                                    categories.add(category);
                                    itemCount++;

                                    Log.d(TAG, "Category loaded: " + categoryName + " with " + totalQuestions + " questions");

                                } catch (Exception e) {
                                    Log.e(TAG, "Error parsing document: " + document.getId(), e);
                                }
                            }

                            // Notify adapter
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }

                            Log.d(TAG, "Total categories loaded: " + categories.size());

                            if (categories.isEmpty()) {
                                Log.w(TAG, "No categories found in Firestore");
                                if (getContext() != null) {
                                    Toast.makeText(getContext(), "No categories available", Toast.LENGTH_SHORT).show();
                                }
                            }

                        } else {
                            Log.e(TAG, "Error getting categories: ", task.getException());
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
                            }
                        }

                        // Mark categories as loaded
                        isCategoriesLoaded = true;
                        checkAllDataLoaded();
                    }
                });
    }

    private void loadUserDetails() {
        if (auth == null || auth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            tvGreetingWithName.setText("Hi, Guest");
            tvLevel.setText("N/A");
            tvPoints.setText("0");
            isUserDataLoaded = true;
            checkAllDataLoaded();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        // Step 1: Fetch basic user details
        db.collection("Users").document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {
                    if (userDoc.exists()) {
                        String username = userDoc.getString("username");
                        String profileImageUrl = userDoc.getString("profileImageUrl");

                        tvGreetingWithName.setText("Hi, " + (username != null ? username : "User"));
                        tvSubGreeting.setText("Let's test your knowledge!");

                        // Load profile image
                        if (getContext() != null && profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Glide.with(getContext())
                                    .load(profileImageUrl)
                                    .placeholder(R.drawable.profile_place_holder)
                                    .error(R.drawable.profile_place_holder)
                                    .circleCrop()
                                    .into(ivUserAvatar);
                        }

                        // Step 2: Fetch leaderboard details
                        db.collection("Users")
                                .document(uid)
                                .collection("LeaderBoardDetails")
                                .document("userStats")
                                .get()
                                .addOnSuccessListener(statsDoc -> {
                                    if (statsDoc.exists()) {
                                        String level = statsDoc.getString("Level");
                                        Long points = statsDoc.getLong("totalPoints");

                                        tvLevel.setText(level != null ? level : "N/A");
                                        tvPoints.setText(String.valueOf(points != null ? points : 0));
                                    } else {
                                        tvLevel.setText("N/A");
                                        tvPoints.setText("0");
                                    }

                                    // Mark user data as loaded
                                    isUserDataLoaded = true;
                                    checkAllDataLoaded();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error loading leaderboard details", e);
                                    tvLevel.setText("N/A");
                                    tvPoints.setText("0");
                                    isUserDataLoaded = true;
                                    checkAllDataLoaded();
                                });
                    } else {
                        tvGreetingWithName.setText("Hi, Guest");
                        tvLevel.setText("N/A");
                        tvPoints.setText("0");
                        isUserDataLoaded = true;
                        checkAllDataLoaded();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading user details", e);
                    tvGreetingWithName.setText("Hi, Guest");
                    tvLevel.setText("N/A");
                    tvPoints.setText("0");
                    isUserDataLoaded = true;
                    checkAllDataLoaded();
                });
    }

    public void refreshData() {
        // Clear existing data
        categories.clear();
        quizHistoryList.clear();

        // Notify adapters
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }

        // Reload all data with shimmer
        startShimmerAndLoadData();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Stop shimmer when fragment is paused
        if (shimmerLayout != null) {
            shimmerLayout.stopShimmer();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Start shimmer again if it's visible
        if (shimmerLayout != null && shimmerLayout.getVisibility() == View.VISIBLE) {
            shimmerLayout.startShimmer();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Clean up shimmer
        if (shimmerLayout != null) {
            shimmerLayout.stopShimmer();
        }
    }

    // Bottom sheet functionality
    private void showQuizDetailsBottomSheet(QuizHistoryModel history) {
        if (getContext() == null) return;

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
        View bottomSheetView = LayoutInflater.from(getContext()).inflate(R.layout.bottom_sheet_quiz_details, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Initialize bottom sheet views
        TextView titleTextView = bottomSheetView.findViewById(R.id.bottomSheetTitle);
        TextView closeButton = bottomSheetView.findViewById(R.id.closeButton);
        RecyclerView questionsRecyclerView = bottomSheetView.findViewById(R.id.questionsRecyclerView);

        titleTextView.setText(history.getQuizTitle() + " - Questions");
        questionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Close button listener
        closeButton.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Load and display questions
        loadQuestionsForHistory(history, questionsRecyclerView);

        bottomSheetDialog.show();
    }

    private void loadQuestionsForHistory(QuizHistoryModel history, RecyclerView recyclerView) {
        if (history.getAllQuestionIds() == null || history.getAllQuestionIds().isEmpty()) {
            if (getContext() != null) {
                Toast.makeText(getContext(), "No questions available for this quiz", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        List<QuestionModel> questions = new ArrayList<>();
        ArrayList<String> allQuestionIds = history.getAllQuestionIds();
        AtomicInteger loadedCount = new AtomicInteger(0);

        for (String questionId : allQuestionIds) {
            boolean isCorrect = history.getCorrectQuestionIds() != null &&
                    history.getCorrectQuestionIds().contains(questionId);

            if ("boot".equals(history.getQuizType())) {
                loadBootQuizQuestionForHistory(history, questionId, questions, recyclerView,
                        allQuestionIds.size(), isCorrect, loadedCount);
            } else {
                loadCategoryQuizQuestionForHistory(history, questionId, questions, recyclerView,
                        allQuestionIds.size(), isCorrect, loadedCount);
            }
        }
    }

    private void loadBootQuizQuestionForHistory(QuizHistoryModel history, String questionId,
                                                List<QuestionModel> questions,
                                                RecyclerView recyclerView, int totalQuestions,
                                                boolean isCorrect, AtomicInteger loadedCount) {
        if (auth == null || auth.getCurrentUser() == null) {
            if (loadedCount.incrementAndGet() == totalQuestions) {
                setupQuestionRecyclerView(questions, recyclerView);
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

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
            question.setCorrectlyAnswered(isCorrect);
            return question;
        } catch (Exception e) {
            Log.e(TAG, "Error creating question from document: " + e.getMessage());
            return null;
        }
    }

    private void setupQuestionRecyclerView(List<QuestionModel> questions, RecyclerView recyclerView) {
        if (getContext() != null) {
            QuestionDetailsAdapter adapter = new QuestionDetailsAdapter(questions);
            recyclerView.setAdapter(adapter);
        }
    }

    // Inner adapter class for home quiz history
    private class HomeQuizHistoryAdapter extends RecyclerView.Adapter<HomeQuizHistoryAdapter.HistoryViewHolder> {
        private List<QuizHistoryModel> historyList;

        public HomeQuizHistoryAdapter(List<QuizHistoryModel> historyList) {
            this.historyList = historyList;
        }

        @NonNull
        @Override
        public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quiz_history, parent, false);
            return new HistoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
            QuizHistoryModel history = historyList.get(position);
            holder.bind(history);
        }

        @Override
        public int getItemCount() {
            return historyList.size();
        }

        public class HistoryViewHolder extends RecyclerView.ViewHolder {
            private ImageView quizTypeIcon;
            private TextView quizTitleText;
            private TextView quizDateText;
            private TextView performanceBadge;
            private TextView totalQuestionsValue;
            private TextView correctAnswersValue;
            private TextView wrongAnswersValue;
            private TextView meritPositionValue;
            private ProgressBar progressBar;

            public HistoryViewHolder(@NonNull View itemView) {
                super(itemView);

                quizTypeIcon = itemView.findViewById(R.id.quizTypeIcon);
                quizTitleText = itemView.findViewById(R.id.quizTitleText);
                quizDateText = itemView.findViewById(R.id.quizDateText);
                performanceBadge = itemView.findViewById(R.id.performanceBadge);
                totalQuestionsValue = itemView.findViewById(R.id.totalQuestionsValue);
                correctAnswersValue = itemView.findViewById(R.id.correctAnswersValue);
                wrongAnswersValue = itemView.findViewById(R.id.wrongAnswersValue);
                meritPositionValue = itemView.findViewById(R.id.meritPositionValue);
                progressBar = itemView.findViewById(R.id.progressBar);

                // Set click listener
                itemView.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        QuizHistoryModel history = historyList.get(position);
                        showQuizDetailsBottomSheet(history);
                    }
                });
            }

            public void bind(QuizHistoryModel history) {
                // Set quiz title
                quizTitleText.setText(history.getQuizTitle() != null ? history.getQuizTitle() : "Quiz");

                // Set quiz type icon
                if ("boot".equals(history.getQuizType())) {
                    quizTypeIcon.setImageResource(R.drawable.ic_boot_quiz);
                } else {
                    quizTypeIcon.setImageResource(R.drawable.ic_category_quiz);
                }

                // Set date
                if (history.getCompletedTime() != null) {
                    CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                            history.getCompletedTime().getTime(),
                            System.currentTimeMillis(),
                            DateUtils.MINUTE_IN_MILLIS
                    );
                    quizDateText.setText(timeAgo);
                } else {
                    quizDateText.setText("Recently");
                }

                // Set performance badge
                int percentage = history.getPercentage();
                performanceBadge.setText(percentage + "%");

                // Set badge color based on performance
                if (percentage >= 80) {
                    performanceBadge.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.success_green)
                    );
                } else if (percentage >= 60) {
                    performanceBadge.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.orange)
                    );
                } else {
                    performanceBadge.setBackgroundTintList(
                            itemView.getContext().getColorStateList(R.color.error_red)
                    );
                }

                // Set stats
                totalQuestionsValue.setText(String.valueOf(history.getTotalQuestions()));
                correctAnswersValue.setText(String.valueOf(history.getCorrectAnswers()));
                wrongAnswersValue.setText(String.valueOf(history.getWrongAnswers()));
                meritPositionValue.setText(history.getMeritPosition() != null ? history.getMeritPosition() : "N/A");

                // Set progress bar
                progressBar.setProgress(percentage);
            }
        }
    }
}