package com.suitexen.quizxen.utils;

import android.app.Activity;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class FirebaseImpliment {

    private static final String TAG = "FirebaseImpliment";
    private Activity activity;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public FirebaseImpliment(Activity activity) {
        this.activity = activity;
        this.db = FirebaseFirestore.getInstance();
        this.mAuth = FirebaseAuth.getInstance();
    }

    /**
     * Add a question to user's favorite questions
     * @param questionCategory The category of the question
     * @param questionId The ID of the question
     * @param quizType The type of quiz ("boot" or "category")
     * @param onComplete Callback interface for completion
     */
    public void addToFavorites(String questionCategory, String questionId, String quizType, OnFavoriteOperationComplete onComplete) {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            if (onComplete != null) {
                onComplete.onFailure("User not authenticated");
            }
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        // First check if question is already in favorites
        checkIfQuestionExists(questionCategory, questionId, quizType, new OnQuestionExistsCallback() {
            @Override
            public void onResult(boolean exists) {
                if (exists) {
                    Toast.makeText(activity, "Question already in favorites", Toast.LENGTH_SHORT).show();
                    if (onComplete != null) {
                        onComplete.onFailure("Question already in favorites");
                    }
                } else {
                    // Add to favorites
                    addQuestionToFavorites(userId, questionCategory, questionId, quizType, onComplete);
                }
            }
        });
    }

    /**
     * Remove a question from user's favorite questions
     * @param questionCategory The category of the question
     * @param questionId The ID of the question
     * @param quizType The type of quiz ("boot" or "category")
     * @param onComplete Callback interface for completion
     */
    public void removeFromFavorites(String questionCategory, String questionId, String quizType, OnFavoriteOperationComplete onComplete) {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            if (onComplete != null) {
                onComplete.onFailure("User not authenticated");
            }
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        // Query to find the document with matching questionCategory, questionId, and quizType
        db.collection("Users")
                .document(userId)
                .collection("FavoritQuestions")
                .whereEqualTo("questionCategory", questionCategory)
                .whereEqualTo("questionId", questionId)
                .whereEqualTo("quizType", quizType)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Document exists, delete it
                            String documentId = queryDocumentSnapshots.getDocuments().get(0).getId();
                            db.collection("Users")
                                    .document(userId)
                                    .collection("FavoritQuestions")
                                    .document(documentId)
                                    .delete()
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            Log.d(TAG, "Question removed from favorites successfully");
                                            Toast.makeText(activity, "Removed from favorites", Toast.LENGTH_SHORT).show();
                                            if (onComplete != null) {
                                                onComplete.onSuccess();
                                            }
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e(TAG, "Error removing question from favorites", e);
                                            Toast.makeText(activity, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
                                            if (onComplete != null) {
                                                onComplete.onFailure("Failed to remove from favorites: " + e.getMessage());
                                            }
                                        }
                                    });
                        } else {
                            Log.d(TAG, "Question not found in favorites");
                            Toast.makeText(activity, "Question not in favorites", Toast.LENGTH_SHORT).show();
                            if (onComplete != null) {
                                onComplete.onFailure("Question not in favorites");
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error querying favorites", e);
                        Toast.makeText(activity, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
                        if (onComplete != null) {
                            onComplete.onFailure("Failed to query favorites: " + e.getMessage());
                        }
                    }
                });
    }

    /**
     * Check if a question is already in user's favorites
     * @param questionCategory The category of the question
     * @param questionId The ID of the question
     * @param quizType The type of quiz ("boot" or "category")
     * @param callback Callback to handle the result
     */
    public void checkIfQuestionExists(String questionCategory, String questionId, String quizType, OnQuestionExistsCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            callback.onResult(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("Users")
                .document(userId)
                .collection("FavoritQuestions")
                .whereEqualTo("questionCategory", questionCategory)
                .whereEqualTo("questionId", questionId)
                .whereEqualTo("quizType", quizType)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        boolean exists = !queryDocumentSnapshots.isEmpty();
                        callback.onResult(exists);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error checking if question exists in favorites", e);
                        callback.onResult(false);
                    }
                });
    }

    /**
     * Add question to favorites collection
     */
    private void addQuestionToFavorites(String userId, String questionCategory, String questionId, String quizType, OnFavoriteOperationComplete onComplete) {
        Map<String, Object> favoriteData = new HashMap<>();
        favoriteData.put("questionCategory", questionCategory);
        favoriteData.put("questionId", questionId);
        favoriteData.put("quizType", quizType); // Added quizType field
        favoriteData.put("addedTime", FieldValue.serverTimestamp());

        db.collection("Users")
                .document(userId)
                .collection("FavoritQuestions")
                .add(favoriteData)
                .addOnSuccessListener(new OnSuccessListener<com.google.firebase.firestore.DocumentReference>() {
                    @Override
                    public void onSuccess(com.google.firebase.firestore.DocumentReference documentReference) {
                        Log.d(TAG, "Question added to favorites with ID: " + documentReference.getId());
                        Toast.makeText(activity, "Added to favorites", Toast.LENGTH_SHORT).show();
                        if (onComplete != null) {
                            onComplete.onSuccess();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error adding question to favorites", e);
                        Toast.makeText(activity, "Failed to add to favorites", Toast.LENGTH_SHORT).show();
                        if (onComplete != null) {
                            onComplete.onFailure("Failed to add to favorites: " + e.getMessage());
                        }
                    }
                });
    }

    // Backward compatibility methods (for old code that doesn't pass quizType)
    public void addToFavorites(String questionCategory, String questionId, OnFavoriteOperationComplete onComplete) {
        addToFavorites(questionCategory, questionId, "category", onComplete); // Default to "category"
    }

    public void removeFromFavorites(String questionCategory, String questionId, OnFavoriteOperationComplete onComplete) {
        removeFromFavorites(questionCategory, questionId, "category", onComplete); // Default to "category"
    }

    public void checkIfQuestionExists(String questionCategory, String questionId, OnQuestionExistsCallback callback) {
        checkIfQuestionExists(questionCategory, questionId, "category", callback); // Default to "category"
    }

    // Callback interfaces
    public interface OnFavoriteOperationComplete {
        void onSuccess();
        void onFailure(String error);
    }

    public interface OnQuestionExistsCallback {
        void onResult(boolean exists);
    }//-----------




    // FirebaseImpliment class এ add করার method

    /**
     * Save quiz history to Firestore
     * @param quizData Map containing quiz completion data
     * @param onComplete Callback interface for completion
     */
    public void saveQuizHistory(Map<String, Object> quizData, OnQuizHistoryOperationComplete onComplete) {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            if (onComplete != null) {
                onComplete.onFailure("User not authenticated");
            }
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        // Add timestamp
        quizData.put("completedTime", FieldValue.serverTimestamp());

        db.collection("Users")
                .document(userId)
                .collection("QuizHistory")
                .add(quizData)
                .addOnSuccessListener(new OnSuccessListener<com.google.firebase.firestore.DocumentReference>() {
                    @Override
                    public void onSuccess(com.google.firebase.firestore.DocumentReference documentReference) {
                        Log.d(TAG, "Quiz history saved with ID: " + documentReference.getId());

                        // Keep only last 20 records
                        maintainHistoryLimit(userId);

                        if (onComplete != null) {
                            onComplete.onSuccess();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error saving quiz history", e);
                        if (onComplete != null) {
                            onComplete.onFailure("Failed to save quiz history: " + e.getMessage());
                        }
                    }
                });
    }

    /**
     * Maintain only last 20 quiz history records
     */
    private void maintainHistoryLimit(String userId) {
        db.collection("Users")
                .document(userId)
                .collection("QuizHistory")
                .orderBy("completedTime", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (queryDocumentSnapshots.size() > 20) {
                            // Delete oldest records beyond 20
                            for (int i = 20; i < queryDocumentSnapshots.size(); i++) {
                                DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(i);
                                doc.getReference().delete();
                            }
                            Log.d(TAG, "Maintained quiz history limit to 20 records");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error maintaining history limit", e);
                    }
                });
    }

    /**
     * Get user's quiz history (last 20 records)
     * @param onComplete Callback to handle the result
     */
    public void getQuizHistory(OnQuizHistoryFetchComplete onComplete) {
        if (mAuth.getCurrentUser() == null) {
            Log.e(TAG, "User not authenticated");
            if (onComplete != null) {
                onComplete.onFailure("User not authenticated");
            }
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("Users")
                .document(userId)
                .collection("QuizHistory")
                .orderBy("completedTime", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        if (onComplete != null) {
                            onComplete.onSuccess(queryDocumentSnapshots);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error fetching quiz history", e);
                        if (onComplete != null) {
                            onComplete.onFailure("Failed to fetch quiz history: " + e.getMessage());
                        }
                    }
                });
    }

    // Callback interfaces - FirebaseImpliment class এর শেষে add করুন
    public interface OnQuizHistoryOperationComplete {
        void onSuccess();
        void onFailure(String error);
    }

    public interface OnQuizHistoryFetchComplete {
        void onSuccess(QuerySnapshot querySnapshot);
        void onFailure(String error);
    }




}