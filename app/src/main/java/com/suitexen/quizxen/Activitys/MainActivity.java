package com.suitexen.quizxen.Activitys;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.suitexen.quizxen.Fragments.HomeFragment;
import com.suitexen.quizxen.Fragments.LeaderBoardFragment;
import com.suitexen.quizxen.Fragments.QuizBootFragment;
import com.suitexen.quizxen.R;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Fix 1: Correct API level check - UPSIDE_DOWN_CAKE is API 34
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            EdgeToEdge.enable(this);
        }

        setContentView(R.layout.activity_main);

        // Apply window insets for edge-to-edge on supported versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }



        // Initialize views
        initializeViews();

        // Set default fragment (Home)
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            bottomNavigationView.setSelectedItemId(R.id.navigation_home);
        }

        // Set up bottom navigation listener
        setupBottomNavigation();
    }

    private void initializeViews() {
        // Initialize Bottom Navigation View
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Create StateListDrawable for active indicator
        StateListDrawable stateListDrawable = new StateListDrawable();
        GradientDrawable activeDrawable = new GradientDrawable();
        activeDrawable.setShape(GradientDrawable.RECTANGLE);
        activeDrawable.setColor(ContextCompat.getColor(this, R.color.my_primary_white));
        activeDrawable.setCornerRadius(16f);

        stateListDrawable.addState(new int[]{android.R.attr.state_selected}, activeDrawable);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.navigation_automation) {
                loadFragment(new QuizBootFragment());
                return true;
            } else if (itemId == R.id.navigation_leaderboard) {
                loadFragment(new LeaderBoardFragment());
                return true;
            } else if (itemId == R.id.navigation_profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }

            return false;
        });
    }

    // Helper method to load fragments
    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            try {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction transaction = fragmentManager.beginTransaction();

                // Add fade animation
                transaction.setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                );

                transaction.replace(R.id.fragment_container, fragment);
                transaction.commitAllowingStateLoss();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        // Only reset navigation if activity is not finishing and not destroyed
        if (!isFinishing() && !isDestroyed()) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_home);
            loadFragment(new HomeFragment());
        }
    }
}