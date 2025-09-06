package com.suitexen.quizxen.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.suitexen.quizxen.Activitys.AutomationActivity;
import com.suitexen.quizxen.Adapters.GeneratedQuizAdapter;
import com.suitexen.quizxen.Models.CustomProgressDialog;
import com.suitexen.quizxen.Models.GeneratedQuiz;
import com.suitexen.quizxen.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class QuizBootFragment extends Fragment {

    private static final String TAG = "QuizBootFragment";
    private static final String GEMINI_API_KEY = "AIzaSyBAXDL_xnPlCLvlA0B3lzZJ73sb_TkbGac";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

    private TextInputEditText etSubject, etPrompt;
    private AutoCompleteTextView spinnerDifficulty, spinnerLanguage;
    private Button btnGenerateQuiz;
    private RecyclerView recyclerView;

    private CustomProgressDialog customProgressDialog;
    private OkHttpClient httpClient;
    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private String currentUserId;

    // Tracking variables
    private int totalQuestions = 10;
    private int savedQuestions = 0;
    private int processedQuestions = 0;

    // Main layout containers
    private View mainContent;
    private View shimmerLayout;

    // RecyclerView
    private GeneratedQuizAdapter generatedQuizAdapter;
    private List<GeneratedQuiz> generatedQuizList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_boot, container, false);

        initViews(view);
        initFirebase();
        setupDropdowns();
        setupClickListeners();
        setupRecyclerView();

        // Initially hide main content and show shimmer
        if (mainContent != null) {
            mainContent.setVisibility(View.GONE);
        }
        if (shimmerLayout != null) {
            shimmerLayout.setVisibility(View.VISIBLE);
        }

        // Show shimmer initially and load data
        showShimmerAndLoadData();

        return view;
    }

    private void initViews(View view) {
        etSubject = view.findViewById(R.id.et_subject);
        etPrompt = view.findViewById(R.id.et_prompt);
        spinnerDifficulty = view.findViewById(R.id.spinner_difficulty);
        spinnerLanguage = view.findViewById(R.id.spinner_language);
        btnGenerateQuiz = view.findViewById(R.id.btn_generate_quiz);
        recyclerView = view.findViewById(R.id.rv_previous_generated_quizzes);

        mainContent = view.findViewById(R.id.quiz_boot_layout);  // Specific layout ID
        shimmerLayout = view.findViewById(R.id.shimmer_layout);  // Add this line
    }



    private void initFirebase() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        httpClient = new OkHttpClient();

        if (firebaseAuth.getCurrentUser() != null) {
            currentUserId = firebaseAuth.getCurrentUser().getUid();
        } else {
            Log.e(TAG, "User not authenticated");
            Toast.makeText(getContext(), "Please login first", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDropdowns() {
        // Setup Difficulty dropdown
        String[] difficultyOptions = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_dropdown_item_1line,
                difficultyOptions
        );
        spinnerDifficulty.setAdapter(difficultyAdapter);

        // Setup Language dropdown
        String[] languageOptions = {"English", "Bengali", "Spanish", "Portuguese", "Italian", "Russian", "Japanese", "Korean", "French", "German", "Chinese"};
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_dropdown_item_1line,
                languageOptions
        );
        spinnerLanguage.setAdapter(languageAdapter);
    }

    private void setupClickListeners() {
        btnGenerateQuiz.setOnClickListener(v -> {
            String subject = etSubject.getText().toString().trim();
            String prompt = etPrompt.getText().toString().trim();
            String difficulty = spinnerDifficulty.getText().toString();
            String language = spinnerLanguage.getText().toString();

            if (validateInputs(subject, prompt, difficulty, language)) {
                generateQuiz(subject, prompt, difficulty, language);
            }
        });
    }

    private void setupRecyclerView() {
        generatedQuizList = new ArrayList<>();
        generatedQuizAdapter = new GeneratedQuizAdapter(generatedQuizList, getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(generatedQuizAdapter);
    }

    // =================== SHIMMER LOADING METHODS ===================

    private void showShimmerAndLoadData() {
        showShimmerEffect();

        // Load data with realistic delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            loadPreviousQuizzes();
        }, 1500); // 1.5 seconds delay for better UX
    }

    private void showShimmerEffect() {
        Log.d(TAG, "Showing shimmer effect");

        if (shimmerLayout != null && mainContent != null) {
            // Hide main content
            mainContent.setVisibility(View.GONE);

            // Show shimmer layout
            shimmerLayout.setVisibility(View.VISIBLE);

            // Start shimmer animation
            if (shimmerLayout instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) shimmerLayout).startShimmer();
            } else {
                startShimmerAnimation();
            }
        }
    }

    private void hideShimmerEffect() {
        Log.d(TAG, "Hiding shimmer effect");

        if (shimmerLayout != null && mainContent != null) {
            // Stop shimmer animation
            if (shimmerLayout instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) shimmerLayout).stopShimmer();
            } else {
                stopShimmerAnimation();
            }

            // Hide shimmer layout
            shimmerLayout.setVisibility(View.GONE);

            // Show main content
            mainContent.setVisibility(View.VISIBLE);
        }
    }

    private void startShimmerAnimation() {
        if (shimmerLayout != null) {
            startShimmerRecursively((ViewGroup) shimmerLayout);
        }
    }

    private void stopShimmerAnimation() {
        if (shimmerLayout != null) {
            stopShimmerRecursively((ViewGroup) shimmerLayout);
        }
    }

    private void startShimmerRecursively(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);

            if (child instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) child).startShimmer();
                Log.d(TAG, "Started shimmer for ShimmerFrameLayout");
            } else if (child instanceof ViewGroup) {
                startShimmerRecursively((ViewGroup) child);
            }
        }
    }

    private void stopShimmerRecursively(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);

            if (child instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) child).stopShimmer();
                Log.d(TAG, "Stopped shimmer for ShimmerFrameLayout");
            } else if (child instanceof ViewGroup) {
                stopShimmerRecursively((ViewGroup) child);
            }
        }
    }

    // Public method to refresh data with shimmer
    public void refreshDataWithShimmer() {
        showShimmerAndLoadData();
    }

    // =================== VALIDATION METHOD ===================

    private boolean validateInputs(String subject, String prompt, String difficulty, String language) {
        if (subject.isEmpty()) {
            etSubject.setError("Subject is required");
            return false;
        }
        if (prompt.isEmpty()) {
            etPrompt.setError("Prompt is required");
            return false;
        }
        if (difficulty.isEmpty()) {
            spinnerDifficulty.setError("Please select difficulty");
            return false;
        }
        if (language.isEmpty()) {
            spinnerLanguage.setError("Please select language");
            return false;
        }
        return true;
    }

    // =================== QUIZ GENERATION METHODS ===================

    private void generateQuiz(String subject, String prompt, String difficulty, String language) {
        if (currentUserId == null) {
            Toast.makeText(getContext(), "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgressDialog();

        // Reset counters and quiz ID
        savedQuestions = 0;
        processedQuestions = 0;
        currentQuizId = null;

        // Create Gemini API request body
        JSONObject requestBody = createGeminiRequestBody(subject, prompt, difficulty, language);
        if (requestBody == null) {
            hideProgressDialog();
            Toast.makeText(getContext(), "Failed to create API request", Toast.LENGTH_SHORT).show();
            return;
        }

        // Make API call to Gemini
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(requestBody.toString(), JSON);

        Request request = new Request.Builder()
                .url(GEMINI_API_URL)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        Log.d(TAG, "Making Gemini API call for subject: " + subject);

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Gemini API call failed", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        hideProgressDialog();
                        Toast.makeText(getContext(), "Failed to generate quiz", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e(TAG, "Gemini API unsuccessful: " + response.code());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            hideProgressDialog();
                            Toast.makeText(getContext(), "API request failed", Toast.LENGTH_SHORT).show();
                        });
                    }
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    Log.d(TAG, "Gemini API response received");
                    parseGeminiResponse(responseBody, subject, difficulty, language);
                } catch (Exception e) {
                    Log.e(TAG, "Error processing Gemini response", e);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            hideProgressDialog();
                            Toast.makeText(getContext(), "Failed to process API response", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            }
        });
    }

    private JSONObject createGeminiRequestBody(String subject, String prompt, String difficulty, String language) {
        try {
            JSONObject requestBody = new JSONObject();

            // Create contents array
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();

            // Create detailed prompt for Gemini
            String geminiPrompt = "Generate exactly 10 unique multiple choice questions based on the topic: " + subject +
                    ". The questions must match the " + difficulty + " difficulty level and be written entirely in " + language + " language.\n\n" +
                    "Additional instructions or context: " + prompt + "\n\n" +
                    "You must return ONLY a valid JSON array in the EXACT format below — without any extra text, explanation, or markdown:\n\n" +
                    "[\n" +
                    "  {\n" +
                    "    \"question\": \"Your question here?\",\n" +
                    "    \"optionA\": \"Option A text\",\n" +
                    "    \"optionB\": \"Option B text\",\n" +
                    "    \"optionC\": \"Option C text\",\n" +
                    "    \"optionD\": \"Option D text\",\n" +
                    "    \"correctAnswer\": \"A\"\n" +
                    "  }\n" +
                    "]\n\n" +
                    "STRICT RULES:\n" +
                    "- Return ONLY the JSON array. No explanation, no markdown, no text before or after.\n" +
                    "- Each object must follow the JSON format exactly.\n" +
                    "- correctAnswer must be one of: A, B, C, or D (as a string).\n" +
                    "- Distribute correctAnswer RANDOMLY across optionA to optionD for each question. Avoid making 'A' the correct answer for all.\n" +
                    "- All questions and options must be relevant, clear, and factually correct.\n" +
                    "- Make sure the JSON is syntactically correct and properly formatted.\n" +
                    "- Ensure that questions are appropriate for the " + difficulty + " level.\n" +
                    "- Focus only on the subject: " + subject + ", and strictly follow the additional requirement: " + prompt + ".";

            part.put("text", geminiPrompt);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

            // Generation configuration
            JSONObject generationConfig = new JSONObject();
            generationConfig.put("temperature", 0.7);
            generationConfig.put("topK", 40);
            generationConfig.put("topP", 0.95);
            generationConfig.put("maxOutputTokens", 4096);
            requestBody.put("generationConfig", generationConfig);

            return requestBody;

        } catch (JSONException e) {
            Log.e(TAG, "Error creating Gemini request body", e);
            return null;
        }
    }

    private void parseGeminiResponse(String responseBody, String subject, String difficulty, String language) {
        try {
            updateProgressDialog("Processing generated questions...", 15);

            JSONObject geminiResponse = new JSONObject(responseBody);

            if (!geminiResponse.has("candidates")) {
                Log.e(TAG, "No candidates in Gemini response");
                return;
            }

            JSONArray candidates = geminiResponse.getJSONArray("candidates");
            if (candidates.length() == 0) {
                Log.e(TAG, "Empty candidates array");
                return;
            }

            JSONObject firstCandidate = candidates.getJSONObject(0);

            // Check if response was blocked
            if (firstCandidate.has("finishReason") &&
                    !firstCandidate.getString("finishReason").equals("STOP")) {
                Log.e(TAG, "Gemini response blocked: " + firstCandidate.getString("finishReason"));
                return;
            }

            JSONObject content = firstCandidate.getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");
            String generatedText = parts.getJSONObject(0).getString("text");

            Log.d(TAG, "Generated text received: " + generatedText.substring(0, Math.min(200, generatedText.length())));

            // Clean and parse the JSON response
            String cleanedJson = cleanJsonResponse(generatedText);
            JSONArray questionsArray = new JSONArray(cleanedJson);

            Log.d(TAG, "Successfully parsed " + questionsArray.length() + " questions");

            updateProgressDialog("Questions parsed successfully!", 20);

            // Process questions and save to Firestore
            processQuestionsAndSave(questionsArray, subject, difficulty, language);

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing Gemini response", e);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    hideProgressDialog();
                    Toast.makeText(getContext(), "Failed to parse questions", Toast.LENGTH_SHORT).show();
                });
            }
        }
    }

    private String cleanJsonResponse(String response) {
        String cleaned = response.trim();

        // Remove markdown code blocks
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }

        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }

        // Extract JSON array
        int arrayStart = cleaned.indexOf('[');
        int arrayEnd = cleaned.lastIndexOf(']');

        if (arrayStart != -1 && arrayEnd != -1 && arrayEnd > arrayStart) {
            cleaned = cleaned.substring(arrayStart, arrayEnd + 1);
        }

        return cleaned.trim();
    }

    private void processQuestionsAndSave(JSONArray questionsArray, String subject, String difficulty, String language) {
        totalQuestions = Math.min(questionsArray.length(), 10);
        processedQuestions = 0;
        savedQuestions = 0;

        updateProgressDialog("Saving questions to database...", 30);

        // Process each question
        for (int i = 0; i < totalQuestions; i++) {
            try {
                JSONObject questionObj = questionsArray.getJSONObject(i);
                saveQuestionToFirestore(questionObj, subject, difficulty, language, i + 1);
            } catch (JSONException e) {
                Log.e(TAG, "Error processing question " + (i + 1), e);
                incrementProcessedCount();
            }
        }
    }

    private String currentQuizId;

    private void saveQuestionToFirestore(JSONObject questionObj, String subject, String difficulty, String language, int questionNumber) {
        try {
            // Create data map for question
            Map<String, Object> questionData = new HashMap<>();
            questionData.put("question", questionObj.getString("question"));
            questionData.put("optionA", questionObj.getString("optionA"));
            questionData.put("optionB", questionObj.getString("optionB"));
            questionData.put("optionC", questionObj.getString("optionC"));
            questionData.put("optionD", questionObj.getString("optionD"));
            questionData.put("correctAnswer", questionObj.getString("correctAnswer"));
            questionData.put("questionNumber", questionNumber);

            Log.d(TAG, "Saving question " + questionNumber + " for subject: " + subject);

            // Generate random quiz ID only once (for the first question)
            if (currentQuizId == null) {
                currentQuizId = UUID.randomUUID().toString();
                Log.d(TAG, "Generated new quiz ID: " + currentQuizId);
            }

            // First, ensure quiz metadata exists
            Map<String, Object> quizMetadata = new HashMap<>();
            quizMetadata.put("subject", subject);
            quizMetadata.put("difficulty", difficulty);
            quizMetadata.put("language", language);
            quizMetadata.put("createdAt", System.currentTimeMillis());
            quizMetadata.put("quizId", currentQuizId);

            DocumentReference quizRef = firestore.collection("Users")
                    .document(currentUserId)
                    .collection("GeneratedQuiz")
                    .document(currentQuizId);

            // Set metadata (merge: true to avoid overwriting existing data)
            quizRef.set(quizMetadata, SetOptions.merge());

            // Save question to subcollection
            quizRef.collection("Questions")
                    .add(questionData)
                    .addOnSuccessListener(documentReference -> {
                        Log.d(TAG, "Question " + questionNumber + " saved successfully with ID: " + documentReference.getId());
                        incrementSavedCount();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error saving question " + questionNumber + " to Firestore", e);
                        incrementProcessedCount();
                    });

        } catch (JSONException e) {
            Log.e(TAG, "Error preparing question data for Firestore", e);
            incrementProcessedCount();
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error in saveQuestionToFirestore", e);
            incrementProcessedCount();
        }
    }

    private synchronized void incrementSavedCount() {
        savedQuestions++;
        processedQuestions++;

        // Update progress
        int progress = (int) ((processedQuestions * 60.0 / totalQuestions) + 30); // 30-90%
        String message = "Saved " + savedQuestions + " of " + totalQuestions + " questions...";
        updateProgressDialog(message, progress);

        checkAllQuestionsProcessed();
    }

    private synchronized void incrementProcessedCount() {
        processedQuestions++;

        // Update progress
        int progress = (int) ((processedQuestions * 60.0 / totalQuestions) + 30); // 30-90%
        String message = "Processing " + processedQuestions + " of " + totalQuestions + " questions...";
        updateProgressDialog(message, progress);

        checkAllQuestionsProcessed();
    }

    private void checkAllQuestionsProcessed() {
        if (processedQuestions >= totalQuestions) {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (savedQuestions > 0) {
                        // Show completion
                        updateProgressDialog("Quiz generated successfully!", 100);

                        // Hide dialog after a short delay and refresh list
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            hideProgressDialog();
                            String message = "Successfully generated " + savedQuestions + " out of " + totalQuestions + " questions!";
                            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
                            Log.d(TAG, "Quiz generation completed: " + message);

                            // Launch AutomationActivity
                            Intent intent = new Intent(getContext(), AutomationActivity.class);
                            intent.putExtra("subject", etSubject.getText().toString());
                            intent.putExtra("from", "QuizBootFragment");
                            intent.putExtra("quizId", currentQuizId);
                            startActivity(intent);

                            // Clear input fields and reset quiz ID
                            clearInputFields();
                            currentQuizId = null;

                            // Refresh previous quizzes list with shimmer
                            refreshDataWithShimmer();

                        }, 1500);

                    } else {
                        hideProgressDialog();
                        Toast.makeText(getContext(), "Failed to generate any questions. Please try again.", Toast.LENGTH_LONG).show();
                        Log.e(TAG, "No questions were saved successfully");
                        currentQuizId = null;
                    }
                });
            }
        }
    }

    private void clearInputFields() {
        etSubject.setText("");
        etPrompt.setText("");
        spinnerDifficulty.setText("");
        spinnerLanguage.setText("");
    }

    // =================== LOAD PREVIOUS QUIZZES ===================


    // =================== LOAD PREVIOUS QUIZZES ===================

    private void loadPreviousQuizzes() {
        if (currentUserId == null) {
            Log.e(TAG, "Current user ID is null");
            hideShimmerEffect();
            return;
        }

        Log.d(TAG, "Loading previous quizzes...");

        firestore.collection("Users")
                .document(currentUserId)
                .collection("GeneratedQuiz")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (getActivity() == null) return; // Fragment detached check

                    generatedQuizList.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        Log.d(TAG, "No previous quizzes found");
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                generatedQuizAdapter.notifyDataSetChanged();
                                hideShimmerEffect();
                            });
                        }
                        return;
                    }

                    List<Task<QuerySnapshot>> questionCountTasks = new ArrayList<>();
                    List<GeneratedQuiz> tempQuizList = new ArrayList<>();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        // Extract data from the main quiz document
                        String subject = document.getString("subject");
                        String difficulty = document.getString("difficulty");
                        String language = document.getString("language");
                        Long createdAt = document.getLong("createdAt");
                        String quizId = document.getId();

                        // Create GeneratedQuiz object with available data
                        GeneratedQuiz quiz = new GeneratedQuiz();
                        quiz.setSubject(subject != null ? subject : "Unknown Subject");
                        quiz.setDifficulty(difficulty != null ? difficulty : "Easy");
                        quiz.setLanguage(language != null ? language : "Bengali");
                        quiz.setCreatedAt(createdAt != null ? createdAt : System.currentTimeMillis());
                        quiz.setQuizId(quizId);

                        tempQuizList.add(quiz);

                        // Create task to get question count for this quiz
                        Task<QuerySnapshot> questionCountTask = firestore.collection("Users")
                                .document(currentUserId)
                                .collection("GeneratedQuiz")
                                .document(quizId)
                                .collection("Questions")
                                .get()
                                .addOnSuccessListener(questionsSnapshot -> {
                                    int questionCount = questionsSnapshot.size();
                                    quiz.setQuestionCount(questionCount);
                                    Log.d(TAG, "Quiz: " + subject + " has " + questionCount + " questions");
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error getting question count for quiz: " + quizId, e);
                                    quiz.setQuestionCount(0);
                                });

                        questionCountTasks.add(questionCountTask);
                    }

                    // Add all temp quizzes to main list
                    generatedQuizList.addAll(tempQuizList);

                    // Wait for all question count tasks to complete
                    Tasks.whenAllComplete(questionCountTasks)
                            .addOnCompleteListener(task -> {
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        try {
                                            // Sort by creation date (newest first) in case order changed
                                            Collections.sort(generatedQuizList, (quiz1, quiz2) ->
                                                    Long.compare(quiz2.getCreatedAt(), quiz1.getCreatedAt()));

                                            // Notify adapter that data has changed
                                            generatedQuizAdapter.notifyDataSetChanged();

                                            // Hide shimmer effect
                                            hideShimmerEffect();

                                            Log.d(TAG, "Loaded " + generatedQuizList.size() + " previous quizzes with question counts");

                                            // Show success message if needed
                                            if (generatedQuizList.size() > 0) {
                                                Log.d(TAG, "Successfully loaded " + generatedQuizList.size() + " quizzes");
                                            }

                                        } catch (Exception e) {
                                            Log.e(TAG, "Error in UI thread while processing quizzes", e);
                                            hideShimmerEffect();
                                            Toast.makeText(getContext(), "Error displaying quizzes", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } else {
                                    Log.w(TAG, "Activity is null when trying to update UI");
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error in whenAllComplete", e);
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        hideShimmerEffect();
                                        Toast.makeText(getContext(), "Error loading quiz details", Toast.LENGTH_SHORT).show();
                                    });
                                }
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading previous quizzes", e);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            hideShimmerEffect();
                            Toast.makeText(getContext(), "Failed to load previous quizzes", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
    }

    // =================== PROGRESS DIALOG METHODS ===================

    private void showProgressDialog() {
        if (customProgressDialog == null) {
            customProgressDialog = new CustomProgressDialog(getContext());
        }
        customProgressDialog.setTitle("Generating Quiz");
        customProgressDialog.setMessage("Creating amazing questions for you...");
        customProgressDialog.show();
    }

    private void hideProgressDialog() {
        if (customProgressDialog != null && customProgressDialog.isShowing()) {
            customProgressDialog.hide();
        }
    }

    private void updateProgressDialog(String message, int progress) {
        if (customProgressDialog != null && customProgressDialog.isShowing()) {
            customProgressDialog.updateProgress(progress, message);
        }
    }

    // =================== LIFECYCLE METHODS ===================

    @Override
    public void onDestroy() {
        super.onDestroy();
        hideProgressDialog();
        stopShimmerAnimation();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopShimmerAnimation();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Only start shimmer if it's currently visible
        if (shimmerLayout != null && shimmerLayout.getVisibility() == View.VISIBLE) {
            startShimmerAnimation();
        }
    }
}