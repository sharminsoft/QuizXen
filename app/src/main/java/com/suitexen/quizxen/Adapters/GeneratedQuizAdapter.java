package com.suitexen.quizxen.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.quizxen.Activitys.AutomationActivity;
import com.suitexen.quizxen.Activitys.QuestionListActivity;
import com.suitexen.quizxen.Models.GeneratedQuiz;
import com.suitexen.quizxen.R;

import java.util.List;

public class GeneratedQuizAdapter extends RecyclerView.Adapter<GeneratedQuizAdapter.GeneratedQuizViewHolder> {

    private List<GeneratedQuiz> generatedQuizList;
    private Context context;

    public GeneratedQuizAdapter(List<GeneratedQuiz> generatedQuizList, Context context) {
        this.generatedQuizList = generatedQuizList;
        this.context = context;
    }

    @NonNull
    @Override
    public GeneratedQuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_generated_quiz, parent, false);
        return new GeneratedQuizViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GeneratedQuizViewHolder holder, int position) {
        GeneratedQuiz quiz = generatedQuizList.get(position);

        // Set quiz data
        holder.tvSubject.setText(quiz.getSubject());
        holder.tvQuestionCount.setText(quiz.getQuestionCount() + " Questions");
        holder.tvTimeAgo.setText(quiz.getTimeAgo());

        // Set difficulty and language if available
        if (quiz.getDifficulty() != null && !quiz.getDifficulty().isEmpty()) {
            holder.tvDifficulty.setText(quiz.getDifficulty());
            holder.tvDifficulty.setVisibility(View.VISIBLE);
        } else {
            holder.tvDifficulty.setVisibility(View.GONE);
        }

        if (quiz.getLanguage() != null && !quiz.getLanguage().isEmpty()) {
            holder.tvLanguage.setText(quiz.getLanguage());
            holder.tvLanguage.setVisibility(View.VISIBLE);
        } else {
            holder.tvLanguage.setVisibility(View.GONE);
        }

        // Set click listener for the entire item
        holder.itemView.setOnClickListener(v -> {
            // Navigate to quiz activity to start the quiz
//            Intent intent = new Intent(context, GeneratedQuizActivity.class);
//            intent.putExtra("subject", quiz.getSubject());
//            intent.putExtra("difficulty", quiz.getDifficulty());
//            intent.putExtra("language", quiz.getLanguage());
//            intent.putExtra("questionCount", quiz.getQuestionCount());
//            context.startActivity(intent);
        });

        // Set click listener for play button
        holder.ivPlay.setOnClickListener(v -> {
            // Same action as item click
            Intent intent = new Intent(context, AutomationActivity.class);
            intent.putExtra("subject", quiz.getSubject());
            intent.putExtra("difficulty", quiz.getDifficulty());
            intent.putExtra("language", quiz.getLanguage());
            intent.putExtra("questionCount", quiz.getQuestionCount());
            intent.putExtra("from", "QuizBootFragment");
            intent.putExtra("quizId", quiz.getQuizId());

            context.startActivity(intent);
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(context, QuestionListActivity.class);
                intent.putExtra("subject", quiz.getSubject());
                intent.putExtra("difficulty", quiz.getDifficulty());
                intent.putExtra("language", quiz.getLanguage());
                intent.putExtra("questionCount", quiz.getQuestionCount());
                intent.putExtra("from", "QuizBootFragment");
                intent.putExtra("quizId", quiz.getQuizId());

                context.startActivity(intent);
            }
        });

        // Set long click listener for delete option
        holder.itemView.setOnLongClickListener(v -> {
            // Show delete confirmation dialog
            showDeleteConfirmationDialog(quiz, position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return generatedQuizList.size();
    }

    private void showDeleteConfirmationDialog(GeneratedQuiz quiz, int position) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
        builder.setTitle("Delete Quiz");
        builder.setMessage("Are you sure you want to delete the quiz \"" + quiz.getSubject() + "\"?");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            deleteQuiz(quiz, position);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.create().show();
    }

    private void deleteQuiz(GeneratedQuiz quiz, int position) {
        // Delete from Firebase
        com.google.firebase.firestore.FirebaseFirestore firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        com.google.firebase.auth.FirebaseAuth firebaseAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            String currentUserId = firebaseAuth.getCurrentUser().getUid();

            firestore.collection("Users")
                    .document(currentUserId)
                    .collection("GeneratedQuiz")
                    .document(quiz.getSubject())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        // Remove from list and notify adapter
                        generatedQuizList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, generatedQuizList.size());
                        Toast.makeText(context, "Quiz deleted successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Failed to delete quiz", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    public void updateList(List<GeneratedQuiz> newList) {
        this.generatedQuizList = newList;
        notifyDataSetChanged();
    }

    public static class GeneratedQuizViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvQuestionCount, tvTimeAgo, tvDifficulty, tvLanguage;
        ImageView ivPlay;

        public GeneratedQuizViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvQuestionCount = itemView.findViewById(R.id.tv_question_count);
            tvTimeAgo = itemView.findViewById(R.id.tv_time_ago);
            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
            tvLanguage = itemView.findViewById(R.id.tv_language);
            ivPlay = itemView.findViewById(R.id.iv_play);
        }
    }
}