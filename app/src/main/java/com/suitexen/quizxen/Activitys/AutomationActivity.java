package com.suitexen.quizxen.Activitys;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.suitexen.quizxen.Models.CustomProgressDialog;
import com.suitexen.quizxen.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AutomationActivity extends AppCompatActivity {

    private static final String TAG = "AutomationActivity";
    private static final String GEMINI_API_KEY = "AIzaSyAey2S7yMkVHCH8D3HSGebTe2q6rGtCt68"; // Replace with your actual API key
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

    private String categoryName, questionCount, subject, from, quizId;
    private CustomProgressDialog customProgressDialog;
    private OkHttpClient httpClient;
    private FirebaseFirestore firestore;

    // Counters for tracking async operations
    private int totalQuestions = 10;
    private int processedQuestions = 0;
    private int savedQuestions = 0;

    Button closeButton, playButton;
    TextView quizTopicText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_automation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        closeButton = findViewById(R.id.closeButton);
        playButton = findViewById(R.id.playButton);
        quizTopicText = findViewById(R.id.quizTopicText);

        // Initialize variables
        categoryName = getIntent().getStringExtra("categoryName");
        questionCount = getIntent().getStringExtra("questionCount");
        subject = getIntent().getStringExtra("subject");
        from = getIntent().getStringExtra("from");
        quizId = getIntent().getStringExtra("quizId");

        quizTopicText.setText(categoryName);

        // Initialize Firebase and HTTP client
        firestore = FirebaseFirestore.getInstance();
        httpClient = new OkHttpClient();

        // Fixed null check - use proper null-safe comparison
        if (from != null && from.equals("QuizBootFragment")) {
            playButton.setOnClickListener(v -> {
                Intent intent = new Intent(AutomationActivity.this, QuizActivity.class);
                intent.putExtra("subject", subject);
                intent.putExtra("quizId", quizId);
                intent.putExtra("from", from);
                startActivity(intent);
            });
        } else {
            checkCategoryQuestionCount();

            playButton.setOnClickListener(v -> {
                Intent intent = new Intent(AutomationActivity.this, QuizActivity.class);
                intent.putExtra("categoryName", categoryName);
                startActivity(intent);
            });
        }

        closeButton.setOnClickListener(v -> {
            finish();
        });
    }

    /**
     * Checks if category has sufficient questions (>100) before proceeding
     */
    private void checkCategoryQuestionCount() {
        showProgressDialog();
        customProgressDialog.setMessage("Checking existing questions...");

        firestore.collection("CategoryQuizzes")
                .document(categoryName)
                .collection("Questions")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int questionCount = queryDocumentSnapshots.size();
                    Log.d(TAG, "Found " + questionCount + " questions for category: " + categoryName);

                    hideProgressDialog();

                    if (questionCount > 100) {
                        // Sufficient questions exist, go directly to quiz
                        Toast.makeText(this, "Category ready! Starting quiz...", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(AutomationActivity.this, QuizActivity.class);
                        intent.putExtra("categoryName", categoryName);
                        startActivity(intent);
                    } else {
                        // Need to generate more questions
                        Toast.makeText(this, "Generating new questions for this category...", Toast.LENGTH_SHORT).show();

                        if (categoryName != null && !categoryName.trim().isEmpty()) {
                            Log.d(TAG, "Starting quiz generation for category: " + categoryName);
                            generateQuizQuestions();
                        } else {
                            Toast.makeText(this, "Invalid category name", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking category questions", e);
                    hideProgressDialog();
                    // If error occurs, proceed with generation
                    Toast.makeText(this, "Checking failed, generating new questions...", Toast.LENGTH_SHORT).show();
                    generateQuizQuestions();
                });
    }

    /**
     * Shows progress dialog to user
     */
    private void showProgressDialog() {
        if (customProgressDialog == null) {
            customProgressDialog = new CustomProgressDialog(this);
        }
        customProgressDialog.setTitle("Generating Quiz");
        customProgressDialog.setMessage("Creating amazing questions for you...");
        customProgressDialog.show();
    }

    /**
     * Hides progress dialog
     */
    private void hideProgressDialog() {
        if (customProgressDialog != null && customProgressDialog.isShowing()) {
            customProgressDialog.hide();
        }
    }

    // Update the progress based on processing state
    private void updateProgressDialog(String message, int progress) {
        if (customProgressDialog != null && customProgressDialog.isShowing()) {
            customProgressDialog.updateProgress(progress, message);
        }
    }

    /**
     * Generates quiz questions using Gemini API
     */
    private void generateQuizQuestions() {
        showProgressDialog();

        // Create Gemini API request body
        JSONObject requestBody = createGeminiRequestBody();
        if (requestBody == null) {
            hideProgressDialog();
            Toast.makeText(this, "Failed to create API request", Toast.LENGTH_SHORT).show();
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

        Log.d(TAG, "Making Gemini API call for category: " + categoryName);

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Gemini API call failed", e);
                runOnUiThread(() -> {
                    hideProgressDialog();
                    Toast.makeText(AutomationActivity.this, "Failed to generate questions", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e(TAG, "Gemini API unsuccessful: " + response.code());
                    runOnUiThread(() -> {
                        hideProgressDialog();
                        Toast.makeText(AutomationActivity.this, "API request failed", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    Log.d(TAG, "Gemini API response received");
                    parseGeminiResponse(responseBody);
                } catch (Exception e) {
                    Log.e(TAG, "Error processing Gemini response", e);
                    runOnUiThread(() -> {
                        hideProgressDialog();
                        Toast.makeText(AutomationActivity.this, "Failed to process API response", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    /**
     * Creates request body for Gemini API
     */
    private JSONObject createGeminiRequestBody() {
        try {
            JSONObject requestBody = new JSONObject();

            // Create contents array
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();

            // Create detailed prompt for Gemini (removed imagePrompt field)
            String geminiPrompt = "Generate exactly 10 unique multiple choice questions about the topic: " + categoryName + ".\n\n" +
                    "Return ONLY a valid JSON array in the EXACT format shown below. No markdown, no explanations, and no extra text should be included:\n\n" +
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
                    "- Return ONLY the JSON array. Do not include any text, explanation, or markdown formatting.\n" +
                    "- correctAnswer must be one of: A, B, C, or D.\n" +
                    "- The correctAnswer must be RANDOMLY distributed across all questions (not always 'A').\n" +
                    "- Each question must be educational and clearly related to the topic: " + categoryName + ".\n" +
                    "- Ensure all options are plausible and the correct answer is factually accurate.\n" +
                    "- Make sure the JSON is syntactically valid and properly formatted with no trailing commas.";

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

    /**
     * Parses Gemini API response and extracts questions
     */
    private void parseGeminiResponse(String responseBody) {
        try {
            // Update progress for parsing
            updateProgressDialog("Processing generated questions...", 30);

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

            // After successful parsing, update progress
            updateProgressDialog("Questions parsed successfully!", 50);

            // Process each question and save to Firestore directly
            processQuestions(questionsArray);

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing Gemini response", e);
            runOnUiThread(() -> {
                hideProgressDialog();
                Toast.makeText(this, "Failed to parse questions", Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Cleans JSON response by removing markdown and extra text
     */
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

    /**
     * Processes questions array and saves directly to Firestore
     */
    private void processQuestions(JSONArray questionsArray) {
        totalQuestions = Math.min(questionsArray.length(), 10);
        processedQuestions = 0;
        savedQuestions = 0;

        // Update progress dialog
        updateProgressDialog("Saving questions to database...", 60);

        // Process each question
        for (int i = 0; i < totalQuestions; i++) {
            try {
                JSONObject questionObj = questionsArray.getJSONObject(i);
                saveQuestionToFirestore(questionObj, i + 1);
            } catch (JSONException e) {
                Log.e(TAG, "Error processing question " + (i + 1), e);
                incrementProcessedCount();
            }
        }
    }

    /**
     * Saves question to Firestore database
     */
    private void saveQuestionToFirestore(JSONObject questionObj, int questionNumber) {
        try {
            // Create data map for Firestore
            Map<String, Object> questionData = new HashMap<>();
            questionData.put("question", questionObj.getString("question"));
            questionData.put("optionA", questionObj.getString("optionA"));
            questionData.put("optionB", questionObj.getString("optionB"));
            questionData.put("optionC", questionObj.getString("optionC"));
            questionData.put("optionD", questionObj.getString("optionD"));
            questionData.put("correctAnswer", questionObj.getString("correctAnswer"));
            questionData.put("questionNumber", questionNumber);
            questionData.put("category", categoryName);
            questionData.put("createdAt", System.currentTimeMillis());

            Log.d(TAG, "Saving question " + questionNumber + " to Firestore");

            // Save to Firestore: CategoryQuizzes collection
            firestore.collection("CategoryQuizzes").document(categoryName).collection("Questions")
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

    /**
     * Increments saved question count and checks if all questions are processed
     */
    private synchronized void incrementSavedCount() {
        savedQuestions++;
        processedQuestions++;

        // Update progress
        int progress = (int) ((processedQuestions * 30.0 / totalQuestions) + 60); // 60-90%
        String message = "Saved " + savedQuestions + " of " + totalQuestions + " questions...";
        updateProgressDialog(message, progress);

        checkAllQuestionsProcessed();
    }

    /**
     * Increments processed question count and checks if all questions are processed
     */
    private synchronized void incrementProcessedCount() {
        processedQuestions++;

        // Update progress
        int progress = (int) ((processedQuestions * 30.0 / totalQuestions) + 60); // 60-90%
        String message = "Processing " + processedQuestions + " of " + totalQuestions + " questions...";
        updateProgressDialog(message, progress);

        checkAllQuestionsProcessed();
    }

    /**
     * Checks if all questions have been processed and shows final result
     */
    private void checkAllQuestionsProcessed() {
        if (processedQuestions >= totalQuestions) {
            runOnUiThread(() -> {
                if (savedQuestions > 0) {
                    // Show completion
                    updateProgressDialog("Quiz ready! Let's start!", 100);

                    // Hide dialog after a short delay
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        hideProgressDialog();
                        String message = "Successfully generated " + savedQuestions + " out of " + totalQuestions + " questions!";
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        Log.d(TAG, "Quiz generation completed: " + message);
                    }, 1500);

                } else {
                    hideProgressDialog();
                    Toast.makeText(this, "Failed to generate any questions. Please try again.", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "No questions were saved successfully");
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        hideProgressDialog();
    }
}