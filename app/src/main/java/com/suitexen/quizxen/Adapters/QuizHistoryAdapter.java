package com.suitexen.quizxen.Adapters;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.quizxen.Models.QuizHistoryModel;
import com.suitexen.quizxen.R;

import java.util.List;

public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.HistoryViewHolder> {
    private List<QuizHistoryModel> historyList;
    private OnHistoryItemClickListener listener;

    public interface OnHistoryItemClickListener {
        void onHistoryItemClick(QuizHistoryModel history);
    }

    public QuizHistoryAdapter(List<QuizHistoryModel> historyList) {
        this.historyList = historyList;
    }

    public void setOnHistoryItemClickListener(OnHistoryItemClickListener listener) {
        this.listener = listener;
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

            // Set click listener for the entire item
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    QuizHistoryModel history = historyList.get(position);
                    listener.onHistoryItemClick(history);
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