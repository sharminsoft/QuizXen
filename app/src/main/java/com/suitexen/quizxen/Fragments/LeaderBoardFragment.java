package com.suitexen.quizxen.Fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.suitexen.quizxen.Adapters.LeaderboardAdapter;
import com.suitexen.quizxen.Models.LeaderboardUser;
import com.suitexen.quizxen.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class LeaderBoardFragment extends Fragment {

    private static final String TAG = "LeaderBoardFragment";

    // Top 3 UI Elements
    private CircleImageView imgFirstPlace, imgSecondPlace, imgThirdPlace;
    private TextView tvFirstName, tvFirstScore, tvSecondName, tvSecondScore, tvThirdName, tvThirdScore;
    private TextView tvNoDataFirst, tvNoDataSecond, tvNoDataThird;

    // RecyclerView for remaining positions
    private RecyclerView recyclerLeaderboard;
    private LeaderboardAdapter adapter;
    private List<LeaderboardUser> leaderboardList;

    // Main content layout
    private LinearLayout leaderboardLayout;

    // Shimmer loading
    private ShimmerFrameLayout shimmerLayout;

    // Firebase
    private FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_leader_board, container, false);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        initViews(view);

        // Setup RecyclerView
        setupRecyclerView();

        // Load leaderboard data from Firestore
        loadLeaderboardFromFirestore();

        return view;
    }

    private void initViews(View view) {
        // Main content layout
        leaderboardLayout = view.findViewById(R.id.leaderboard_layout);

        // Shimmer layout
        shimmerLayout = view.findViewById(R.id.shimmer_layout);

        // Top 3 positions
        imgFirstPlace = view.findViewById(R.id.img_first_place);
        imgSecondPlace = view.findViewById(R.id.img_second_place);
        imgThirdPlace = view.findViewById(R.id.img_third_place);

        tvFirstName = view.findViewById(R.id.tv_first_name);
        tvFirstScore = view.findViewById(R.id.tv_first_score);
        tvSecondName = view.findViewById(R.id.tv_second_name);
        tvSecondScore = view.findViewById(R.id.tv_second_score);
        tvThirdName = view.findViewById(R.id.tv_third_name);
        tvThirdScore = view.findViewById(R.id.tv_third_score);

        // RecyclerView
        recyclerLeaderboard = view.findViewById(R.id.recycler_leaderboard);
    }

    private void setupRecyclerView() {
        leaderboardList = new ArrayList<>();
        adapter = new LeaderboardAdapter(leaderboardList, getContext());
        recyclerLeaderboard.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerLeaderboard.setAdapter(adapter);
    }

    private void loadLeaderboardFromFirestore() {
        showShimmerLoading(true);

        // Get all users from the main Users collection
        db.collection("Users")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            List<String> userIds = new ArrayList<>();

                            // Collect all user IDs
                            for (DocumentSnapshot document : task.getResult()) {
                                userIds.add(document.getId());
                            }

                            // Now fetch leaderboard details for each user
                            fetchAllUserStats(userIds);

                        } else {
                            Log.e(TAG, "Error getting users: ", task.getException());
                            showShimmerLoading(false);
                            if (getContext() != null) {
                                Toast.makeText(getContext(), "Error loading leaderboard", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    private void fetchAllUserStats(List<String> userIds) {
        List<LeaderboardUser> tempLeaderboardList = new ArrayList<>();
        final int[] completedRequests = {0};
        final int totalRequests = userIds.size();

        if (totalRequests == 0) {
            showShimmerLoading(false);
            updateUI(tempLeaderboardList);
            return;
        }

        for (String userId : userIds) {
            // Fetch user's basic info and stats
            fetchUserDetails(userId, tempLeaderboardList, completedRequests, totalRequests);
        }
    }

    private void fetchUserDetails(String userId, List<LeaderboardUser> tempList, int[] completedRequests, int totalRequests) {
        // First get user's basic info
        db.collection("Users").document(userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult().exists()) {
                            DocumentSnapshot userDoc = task.getResult();
                            String username = userDoc.getString("username");
                            String profileImageUrl = userDoc.getString("profileImageUrl");

                            // Then get user's stats
                            db.collection("Users")
                                    .document(userId)
                                    .collection("LeaderBoardDetails")
                                    .document("userStats")
                                    .get()
                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                            if (task.isSuccessful() && task.getResult().exists()) {
                                                DocumentSnapshot statsDoc = task.getResult();

                                                // Get total points, default to 0 if not found
                                                Long totalPointsLong = statsDoc.getLong("totalPoints");
                                                int totalPoints = totalPointsLong != null ? totalPointsLong.intValue() : 0;

                                                // Get other stats
                                                Long totalCorrectAns = statsDoc.getLong("TotalCorrectAns");
                                                Long totalQuizzes = statsDoc.getLong("TotalNumberOfPlayingQuiz");
                                                String level = statsDoc.getString("Level");

                                                // Create LeaderboardUser object using the full constructor
                                                LeaderboardUser user = new LeaderboardUser(
                                                        username != null ? username : "Unknown User",
                                                        String.valueOf(totalPoints),
                                                        profileImageUrl != null ? profileImageUrl : "",
                                                        userId,
                                                        totalCorrectAns != null ? totalCorrectAns.intValue() : 0,
                                                        totalQuizzes != null ? totalQuizzes.intValue() : 0,
                                                        level != null ? level : "Novice"
                                                );

                                                synchronized (tempList) {
                                                    tempList.add(user);
                                                }
                                            } else {
                                                // Create a basic user with 0 stats if no stats document exists
                                                LeaderboardUser user = new LeaderboardUser(
                                                        username != null ? username : "Unknown User",
                                                        "0",
                                                        profileImageUrl != null ? profileImageUrl : "",
                                                        userId,
                                                        0,
                                                        0,
                                                        "Novice"
                                                );

                                                synchronized (tempList) {
                                                    tempList.add(user);
                                                }
                                            }

                                            // Check if all requests completed
                                            synchronized (completedRequests) {
                                                completedRequests[0]++;
                                                if (completedRequests[0] == totalRequests) {
                                                    // All requests completed, sort and update UI
                                                    sortAndUpdateLeaderboard(tempList);
                                                }
                                            }
                                        }
                                    });
                        } else {
                            // Handle case where user document doesn't exist
                            synchronized (completedRequests) {
                                completedRequests[0]++;
                                if (completedRequests[0] == totalRequests) {
                                    sortAndUpdateLeaderboard(tempList);
                                }
                            }
                        }
                    }
                });
    }

    private void sortAndUpdateLeaderboard(List<LeaderboardUser> userList) {
        // Sort users by total points in descending order
        Collections.sort(userList, new Comparator<LeaderboardUser>() {
            @Override
            public int compare(LeaderboardUser user1, LeaderboardUser user2) {
                int points1 = user1.getScoreAsInt();
                int points2 = user2.getScoreAsInt();

                // Primary sort: by points (descending)
                if (points1 != points2) {
                    return Integer.compare(points2, points1);
                }

                // Secondary sort: by total correct answers (descending)
                if (user1.getTotalCorrectAnswers() != user2.getTotalCorrectAnswers()) {
                    return Integer.compare(user2.getTotalCorrectAnswers(), user1.getTotalCorrectAnswers());
                }

                // Tertiary sort: by total quizzes (ascending - fewer quizzes with same points is better)
                return Integer.compare(user1.getTotalQuizzes(), user2.getTotalQuizzes());
            }
        });

        // Assign ranks after sorting
        for (int i = 0; i < userList.size(); i++) {
            userList.get(i).setRank(i + 1); // Rank starts from 1
        }

        // Update UI on main thread
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    showShimmerLoading(false);
                    updateUI(userList);
                }
            });
        }
    }

    private void updateUI(List<LeaderboardUser> userList) {
        if (userList.isEmpty()) {
            // Show no data message
            showNoDataMessage();
            return;
        }

        // Update top 3 users
        setTopThreeUsers(userList);

        // Update RecyclerView with remaining users (starting from rank 4)
        updateRecyclerView(userList);
    }

    private void setTopThreeUsers(List<LeaderboardUser> userList) {
        // Reset visibility
        resetTopThreeVisibility();

        // 1st Place
        if (userList.size() >= 1) {
            LeaderboardUser first = userList.get(0);
            tvFirstName.setText(first.getName());
            tvFirstScore.setText(first.getScore() + " pts");
            tvFirstName.setVisibility(View.VISIBLE);
            tvFirstScore.setVisibility(View.VISIBLE);
            imgFirstPlace.setVisibility(View.VISIBLE);

            // Load profile image if available
            loadProfileImage(first.getProfileImageUrl(), imgFirstPlace);
        }

        // 2nd Place
        if (userList.size() >= 2) {
            LeaderboardUser second = userList.get(1);
            tvSecondName.setText(second.getName());
            tvSecondScore.setText(second.getScore() + " pts");
            tvSecondName.setVisibility(View.VISIBLE);
            tvSecondScore.setVisibility(View.VISIBLE);
            imgSecondPlace.setVisibility(View.VISIBLE);

            loadProfileImage(second.getProfileImageUrl(), imgSecondPlace);
        }

        // 3rd Place
        if (userList.size() >= 3) {
            LeaderboardUser third = userList.get(2);
            tvThirdName.setText(third.getName());
            tvThirdScore.setText(third.getScore() + " pts");
            tvThirdName.setVisibility(View.VISIBLE);
            tvThirdScore.setVisibility(View.VISIBLE);
            imgThirdPlace.setVisibility(View.VISIBLE);

            loadProfileImage(third.getProfileImageUrl(), imgThirdPlace);
        }
    }

    private void resetTopThreeVisibility() {
        tvFirstName.setVisibility(View.GONE);
        tvFirstScore.setVisibility(View.GONE);
        tvSecondName.setVisibility(View.GONE);
        tvSecondScore.setVisibility(View.GONE);
        tvThirdName.setVisibility(View.GONE);
        tvThirdScore.setVisibility(View.GONE);
        imgFirstPlace.setVisibility(View.GONE);
        imgSecondPlace.setVisibility(View.GONE);
        imgThirdPlace.setVisibility(View.GONE);
    }

    private void updateRecyclerView(List<LeaderboardUser> userList) {
        leaderboardList.clear();

        // Add users from rank 4 onwards
        for (int i = 3; i < userList.size(); i++) {
            leaderboardList.add(userList.get(i));
        }

        adapter.notifyDataSetChanged();
    }

    private void loadProfileImage(String imageUrl, ImageView imageView) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Use Glide to load image
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.profile_placeholder)
                    .error(R.drawable.profile_placeholder)
                    .into(imageView);
        } else {
            // Set default profile image
            imageView.setImageResource(R.drawable.profile_placeholder);
        }
    }

    /**
     * Show or hide shimmer loading animation
     * @param show true to show shimmer, false to hide
     */
    private void showShimmerLoading(boolean show) {
        if (show) {
            // Show shimmer and hide main content
            shimmerLayout.setVisibility(View.VISIBLE);
            shimmerLayout.startShimmer();
            leaderboardLayout.setVisibility(View.GONE);
        } else {
            // Hide shimmer and show main content
            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
            leaderboardLayout.setVisibility(View.VISIBLE);
        }
    }

    private void showNoDataMessage() {
        // You can customize this method to show a proper no data message
        // For now, we'll just show the main layout
        showShimmerLoading(false);
    }

    // Public method to refresh leaderboard
    public void refreshLeaderboard() {
        loadLeaderboardFromFirestore();
    }

    // Method to update leaderboard with real data (keeping for backward compatibility)
    public void updateLeaderboard(List<LeaderboardUser> newData) {
        if (newData != null && !newData.isEmpty()) {
            showShimmerLoading(false);
            updateUI(newData);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Start shimmer if it's visible
        if (shimmerLayout.getVisibility() == View.VISIBLE) {
            shimmerLayout.startShimmer();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Stop shimmer to save resources
        if (shimmerLayout != null) {
            shimmerLayout.stopShimmer();
        }
    }
}