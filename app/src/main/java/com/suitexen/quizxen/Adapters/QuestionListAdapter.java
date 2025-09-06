package com.suitexen.quizxen.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.suitexen.quizxen.Models.Question;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.utils.FirebaseImpliment;

import java.util.List;

public class QuestionListAdapter extends RecyclerView.Adapter<QuestionListAdapter.QuestionViewHolder> {

    private static final String TAG = "QuestionListAdapter";

    private List<Question> questionList;
    private Context context;
    private FirebaseImpliment firebaseImpliment;
    private String subject; // This will be questionCategory
    private String quizId; // This will be used for boot type questions
    private String from; // To determine quiz type

    // Firebase
    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;

    public static String staticFrom = "";

    public QuestionListAdapter(List<Question> questionList, Context context, boolean isFavoriteView) {
        this.questionList = questionList;
        this.context = context;

        // Initialize Firebase
        this.firestore = FirebaseFirestore.getInstance();
        this.firebaseAuth = FirebaseAuth.getInstance();

        // Initialize FirebaseImpliment if context is Activity
        if (context instanceof android.app.Activity) {
            this.firebaseImpliment = new FirebaseImpliment((android.app.Activity) context);
        }
    }

    // Method to set additional data needed for remove functionality
    public void setAdditionalData(String subject, String quizId, String from) {
        this.subject = subject;
        this.quizId = quizId;
        this.from = from;
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_question_list, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        Question question = questionList.get(position);

        // Check if this is favorite view
        if (staticFrom != null && staticFrom.equals("Favourites")) {
            holder.removeFavoriteBtn.setVisibility(View.VISIBLE);
        } else {
            holder.removeFavoriteBtn.setVisibility(View.GONE);
        }

        // Set question number
        holder.tvQuestionNumber.setText("Question " + (position + 1));

        // Set question text
        holder.tvQuestion.setText(question.getQuestion());

        // Set options
        holder.tvOptionA.setText("A) " + question.getOptionA());
        holder.tvOptionB.setText("B) " + question.getOptionB());
        holder.tvOptionC.setText("C) " + question.getOptionC());
        holder.tvOptionD.setText("D) " + question.getOptionD());

        // Highlight correct answer
        String correctAnswer = question.getCorrectAnswer();
        resetOptionStyles(holder);

        if (correctAnswer != null) {
            switch (correctAnswer.toUpperCase()) {
                case "A":
                    highlightCorrectAnswer(holder.tvOptionA);
                    break;
                case "B":
                    highlightCorrectAnswer(holder.tvOptionB);
                    break;
                case "C":
                    highlightCorrectAnswer(holder.tvOptionC);
                    break;
                case "D":
                    highlightCorrectAnswer(holder.tvOptionD);
                    break;
            }
        }

        holder.removeFavoriteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Remove question from favorite list
                removeFavoriteQuestion(question, position);
            }
        });
    }

    private void removeFavoriteQuestion(Question question, int position) {
        if (firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId = firebaseAuth.getCurrentUser().getUid();
        String questionId = question.getQuestionId();

        Log.d(TAG, "Attempting to remove favorite question: " + questionId);

        // Query to find the favorite document to delete
        firestore.collection("Users")
                .document(currentUserId)
                .collection("FavoritQuestions")
                .whereEqualTo("questionId", questionId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Delete the first matching document (should be only one)
                        queryDocumentSnapshots.getDocuments().get(0).getReference()
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Favorite question removed successfully");

                                    // Remove from local list and update UI
                                    questionList.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position, questionList.size());

                                    Toast.makeText(context, "Question removed from favorites", Toast.LENGTH_SHORT).show();

                                    // If no more questions, show empty message
                                    if (questionList.isEmpty()) {
                                        Toast.makeText(context, "No more favorite questions", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error removing favorite question", e);
                                    Toast.makeText(context, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Log.w(TAG, "Favorite question not found in database: " + questionId);
                        Toast.makeText(context, "Question not found in favorites", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error querying favorite questions", e);
                    Toast.makeText(context, "Failed to remove from favorites", Toast.LENGTH_SHORT).show();
                });
    }

    private void resetOptionStyles(QuestionViewHolder holder) {
        // Reset all options to default style
        holder.tvOptionA.setTextColor(context.getResources().getColor(android.R.color.white));
        holder.tvOptionB.setTextColor(context.getResources().getColor(android.R.color.white));
        holder.tvOptionC.setTextColor(context.getResources().getColor(android.R.color.white));
        holder.tvOptionD.setTextColor(context.getResources().getColor(android.R.color.white));

        holder.tvOptionA.setBackgroundResource(R.drawable.option_background_default);
        holder.tvOptionB.setBackgroundResource(R.drawable.option_background_default);
        holder.tvOptionC.setBackgroundResource(R.drawable.option_background_default);
        holder.tvOptionD.setBackgroundResource(R.drawable.option_background_default);
    }

    private void highlightCorrectAnswer(TextView textView) {
        textView.setTextColor(context.getResources().getColor(android.R.color.white));
        textView.setBackgroundResource(R.drawable.option_background_correct);
    }

    @Override
    public int getItemCount() {
        return questionList.size();
    }

    public void updateList(List<Question> newList) {
        this.questionList = newList;
        notifyDataSetChanged();
    }

    public static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestion, tvOptionA, tvOptionB, tvOptionC, tvOptionD;
        ImageView removeFavoriteBtn;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);

            tvQuestionNumber = itemView.findViewById(R.id.tv_question_number);
            tvQuestion = itemView.findViewById(R.id.tv_question);
            tvOptionA = itemView.findViewById(R.id.tv_option_a);
            tvOptionB = itemView.findViewById(R.id.tv_option_b);
            tvOptionC = itemView.findViewById(R.id.tv_option_c);
            tvOptionD = itemView.findViewById(R.id.tv_option_d);
            removeFavoriteBtn = itemView.findViewById(R.id.removeFavoriteBtn);
        }
    }
}