package com.suitexen.quizxen.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.suitexen.quizxen.Models.LeaderboardUser;
import com.suitexen.quizxen.R;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder> {

    private List<LeaderboardUser> userList;
    private Context context;

    public LeaderboardAdapter(List<LeaderboardUser> userList, Context context) {
        this.userList = userList;
        this.context = context;
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_leaderboard, parent, false);
        return new LeaderboardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int position) {
        LeaderboardUser user = userList.get(position);

        // Set rank
        holder.tvRank.setText(String.valueOf(position + 4));

        // Set name
        holder.tvName.setText(user.getName());

        // Set score with "pts" suffix
        holder.tvScore.setText(user.getScore() + " pts");

        // Set ranking level (if available)
        // Set ranking level (if available)
        if (holder.tvRankingLevel != null) {
            if (user.getLevel() != null && !user.getLevel().isEmpty()) {
                holder.tvRankingLevel.setText(user.getLevel());
                holder.tvRankingLevel.setVisibility(View.VISIBLE);
            } else {
                holder.tvRankingLevel.setVisibility(View.GONE);
            }
        }

        // Set additional stats (if available in layout)
        if (holder.tvStats != null) {
            String stats = "Correct: " + user.getTotalCorrectAnswers() +
                    " | Quizzes: " + user.getTotalQuizzes();
            if (user.getTotalQuizzes() > 0) {
                stats += " | Accuracy: " + String.format("%.1f%%", user.getAccuracyPercentage());
            }
            holder.tvStats.setText(stats);
        }

        // Load profile image
        loadProfileImage(user, holder.imgProfile);

        // Set rank background color based on position
       // setRankBackgroundColor(holder, user.getRank());
    }

    private void loadProfileImage(LeaderboardUser user, ImageView imageView) {
        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
            // Use Glide or Picasso to load image
             Glide.with(context)
                 .load(user.getProfileImageUrl())
                 .placeholder(R.drawable.profile_placeholder)
                 .error(R.drawable.profile_placeholder)
                 .circleCrop()
                 .into(imageView);

            // For now, set placeholder
            imageView.setImageResource(R.drawable.profile_placeholder);
        } else {
            // Set default profile image
            imageView.setImageResource(R.drawable.profile_placeholder);
        }
    }

    /*

    private void setRankBackgroundColor(LeaderboardViewHolder holder, int rank) {
        // Set different background colors for different rank ranges
        if (rank <= 10) {
            // Top 10 - Gold color
            holder.tvRank.setBackgroundResource(R.drawable.rank_gold_background);
        } else if (rank <= 50) {
            // Top 50 - Silver color
            holder.tvRank.setBackgroundResource(R.drawable.rank_silver_background);
        } else if (rank <= 100) {
            // Top 100 - Bronze color
            holder.tvRank.setBackgroundResource(R.drawable.rank_bronze_background);
        } else {
            // Default color
            holder.tvRank.setBackgroundResource(R.drawable.rank_default_background);
        }
    }

     */

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    public static class LeaderboardViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvName, tvScore, tvRankingLevel, tvStats;
        CircleImageView imgProfile;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRank = itemView.findViewById(R.id.tv_rank);
            tvName = itemView.findViewById(R.id.tv_name);
            tvScore = itemView.findViewById(R.id.tv_score);
            imgProfile = itemView.findViewById(R.id.img_profile);

            // Optional views (add to layout if needed)
            tvRankingLevel = itemView.findViewById(R.id.tv_ranking_level);
            tvStats = itemView.findViewById(R.id.tv_stats);
        }
    }

    // Method to update data
    public void updateData(List<LeaderboardUser> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }

    // Method to add single user
    public void addUser(LeaderboardUser user) {
        if (userList != null) {
            userList.add(user);
            notifyItemInserted(userList.size() - 1);
        }
    }

    // Method to clear all data
    public void clearData() {
        if (userList != null) {
            int size = userList.size();
            userList.clear();
            notifyItemRangeRemoved(0, size);
        }
    }

    // Method to get user at position
    public LeaderboardUser getUserAt(int position) {
        if (userList != null && position >= 0 && position < userList.size()) {
            return userList.get(position);
        }
        return null;
    }

    // Method to find user by ID
    public int findUserPosition(String userId) {
        if (userList != null && userId != null) {
            for (int i = 0; i < userList.size(); i++) {
                LeaderboardUser user = userList.get(i);
                if (userId.equals(user.getUserId())) {
                    return i;
                }
            }
        }
        return -1;
    }
}