package com.suitexen.quizxen.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.quizxen.Models.QuestionModel;
import com.suitexen.quizxen.R;

import java.util.List;

public class QuestionDetailsAdapter extends RecyclerView.Adapter<QuestionDetailsAdapter.QuestionViewHolder> {
    private List<QuestionModel> questions;
    private Context context;

    public QuestionDetailsAdapter(List<QuestionModel> questions) {
        this.questions = questions;
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        this.context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_question_list, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        QuestionModel question = questions.get(position);
        holder.bind(question, position + 1);
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    public class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestion, tvOptionA, tvOptionB, tvOptionC, tvOptionD;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);

            tvQuestionNumber = itemView.findViewById(R.id.tv_question_number);
            tvQuestion = itemView.findViewById(R.id.tv_question);
            tvOptionA = itemView.findViewById(R.id.tv_option_a);
            tvOptionB = itemView.findViewById(R.id.tv_option_b);
            tvOptionC = itemView.findViewById(R.id.tv_option_c);
            tvOptionD = itemView.findViewById(R.id.tv_option_d);
        }

        public void bind(QuestionModel question, int position) {
            // Set question number
            tvQuestionNumber.setText("Question " + position);

            // Set question text
            tvQuestion.setText(question.getQuestion());

            // Set options
            tvOptionA.setText("A) " + question.getOptionA());
            tvOptionB.setText("B) " + question.getOptionB());
            tvOptionC.setText("C) " + question.getOptionC());
            tvOptionD.setText("D) " + question.getOptionD());

            // Reset all options to default style first
            resetOptionStyles();

            // Get correct answer
            String correctAnswer = question.getCorrectAnswer();

            // Highlight correct answer in green
            if (correctAnswer != null) {
                switch (correctAnswer.toUpperCase()) {
                    case "A":
                        highlightCorrectAnswer(tvOptionA);
                        break;
                    case "B":
                        highlightCorrectAnswer(tvOptionB);
                        break;
                    case "C":
                        highlightCorrectAnswer(tvOptionC);
                        break;
                    case "D":
                        highlightCorrectAnswer(tvOptionD);
                        break;
                }
            }

            // If this question was answered incorrectly, show it differently
            if (!question.isCorrectlyAnswered()) {
                // You can add additional styling for wrong answers here
                // For example, add a red border to the card or change question number color
                tvQuestionNumber.setTextColor(context.getResources().getColor(R.color.error_red));
            } else {
                // Question was answered correctly
                tvQuestionNumber.setTextColor(context.getResources().getColor(R.color.success_green));
            }
        }

        private void resetOptionStyles() {
            // Reset all options to default style
            tvOptionA.setTextColor(context.getResources().getColor(android.R.color.white));
            tvOptionB.setTextColor(context.getResources().getColor(android.R.color.white));
            tvOptionC.setTextColor(context.getResources().getColor(android.R.color.white));
            tvOptionD.setTextColor(context.getResources().getColor(android.R.color.white));

            tvOptionA.setBackgroundResource(R.drawable.option_background_default);
            tvOptionB.setBackgroundResource(R.drawable.option_background_default);
            tvOptionC.setBackgroundResource(R.drawable.option_background_default);
            tvOptionD.setBackgroundResource(R.drawable.option_background_default);
        }

        private void highlightCorrectAnswer(TextView textView) {
            textView.setTextColor(context.getResources().getColor(android.R.color.white));
            textView.setBackgroundResource(R.drawable.option_background_correct);
        }
    }
}