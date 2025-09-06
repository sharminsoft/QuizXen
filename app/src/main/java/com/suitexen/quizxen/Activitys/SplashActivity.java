package com.suitexen.quizxen.Activitys;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.suitexen.quizxen.R;
import com.suitexen.quizxen.SignupSignIn.SigninActivity;

public class SplashActivity extends AppCompatActivity {

    private LinearLayout mainContainer;
    private FrameLayout logoContainer;
    private CardView appLogo;
    private TextView[] letterViews;
    private TextView tagline;
    private ProgressBar loadingProgress;
    private View[] particles;

    // Animation duration constants
    private static final int LOGO_ANIMATION_DURATION = 1000;
    private static final int LETTER_ANIMATION_DURATION = 150;
    private static final int TAGLINE_ANIMATION_DURATION = 800;
    private static final int TOTAL_SPLASH_DURATION = 3500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        startSplashAnimations();

        // Navigate to main activity after splash duration
        new Handler().postDelayed(() -> {
            // Replace MainActivity.class with your main activity
            Intent intent = new Intent(SplashActivity.this, SigninActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, TOTAL_SPLASH_DURATION);
    }

    private void initializeViews() {
        mainContainer = findViewById(R.id.mainContainer);
        logoContainer = findViewById(R.id.logoContainer);
        appLogo = findViewById(R.id.appLogo);
        tagline = findViewById(R.id.tagline);
        loadingProgress = findViewById(R.id.loadingProgress);

        // Initialize letter TextViews
        letterViews = new TextView[8];
        letterViews[0] = findViewById(R.id.letter_q);
        letterViews[1] = findViewById(R.id.letter_u);
        letterViews[2] = findViewById(R.id.letter_i);
        letterViews[3] = findViewById(R.id.letter_z1);
        letterViews[4] = findViewById(R.id.letter_z2);
        letterViews[5] = findViewById(R.id.letter_l);
        letterViews[6] = findViewById(R.id.letter_e);
        letterViews[7] = findViewById(R.id.letter_s);

        // Initialize particle views
        particles = new View[4];
        particles[0] = findViewById(R.id.particle1);
        particles[1] = findViewById(R.id.particle2);
        particles[2] = findViewById(R.id.particle3);
        particles[3] = findViewById(R.id.particle4);

        // Set initial states
        mainContainer.setAlpha(0f);
        mainContainer.setScaleX(0.5f);
        mainContainer.setScaleY(0.5f);
    }

    private void startSplashAnimations() {
        // Start container entrance animation
        animateContainerEntrance();

        // Start background particle animations
        animateParticles();

        // Start logo animation after container appears
        new Handler().postDelayed(this::animateLogo, 300);

        // Start letter animations after logo
        new Handler().postDelayed(this::animateLetters, 800);

        // Start tagline animation
        new Handler().postDelayed(this::animateTagline, 1500);

        // Start progress indicator
        new Handler().postDelayed(this::animateProgressBar, 2000);
    }

    private void animateContainerEntrance() {
        AnimatorSet containerSet = new AnimatorSet();

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(mainContainer, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(mainContainer, "scaleX", 0.5f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(mainContainer, "scaleY", 0.5f, 1f);

        containerSet.playTogether(fadeIn, scaleX, scaleY);
        containerSet.setDuration(800);
        containerSet.setInterpolator(new DecelerateInterpolator());
        containerSet.start();
    }

    private void animateLogo() {
        // Logo bounce animation
        AnimatorSet logoSet = new AnimatorSet();

        // Initial scale up with bounce
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(appLogo, "scaleX", 0f, 1.2f, 1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(appLogo, "scaleY", 0f, 1.2f, 1f);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(appLogo, "rotation", 0f, 360f);

        logoSet.playTogether(scaleUpX, scaleUpY, rotation);
        logoSet.setDuration(LOGO_ANIMATION_DURATION);
        logoSet.setInterpolator(new BounceInterpolator());
        logoSet.start();

        // Add floating animation
        startLogoFloatingAnimation();
    }

    private void startLogoFloatingAnimation() {
        ObjectAnimator floatAnimation = ObjectAnimator.ofFloat(appLogo, "translationY", 0f, -15f, 0f);
        floatAnimation.setDuration(2000);
        floatAnimation.setRepeatCount(ValueAnimator.INFINITE);
        floatAnimation.setRepeatMode(ValueAnimator.REVERSE);
        floatAnimation.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnimation.start();
    }

    private void animateLetters() {
        for (int i = 0; i < letterViews.length; i++) {
            final TextView letter = letterViews[i];

            new Handler().postDelayed(() -> {
                AnimatorSet letterSet = new AnimatorSet();

                ObjectAnimator fadeIn = ObjectAnimator.ofFloat(letter, "alpha", 0f, 1f);
                ObjectAnimator slideUp = ObjectAnimator.ofFloat(letter, "translationY", 50f, 0f);
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(letter, "scaleX", 0f, 1.2f, 1f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(letter, "scaleY", 0f, 1.2f, 1f);

                letterSet.playTogether(fadeIn, slideUp, scaleX, scaleY);
                letterSet.setDuration(LETTER_ANIMATION_DURATION);
                letterSet.setInterpolator(new OvershootInterpolator());
                letterSet.start();

            }, i * 100); // Stagger each letter by 100ms
        }
    }

    private void animateTagline() {
        AnimatorSet taglineSet = new AnimatorSet();

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f);
        ObjectAnimator slideUp = ObjectAnimator.ofFloat(tagline, "translationY", 30f, 0f);

        taglineSet.playTogether(fadeIn, slideUp);
        taglineSet.setDuration(TAGLINE_ANIMATION_DURATION);
        taglineSet.setInterpolator(new DecelerateInterpolator());
        taglineSet.start();
    }

    private void animateProgressBar() {
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(loadingProgress, "alpha", 0f, 1f);
        fadeIn.setDuration(500);
        fadeIn.setInterpolator(new DecelerateInterpolator());
        fadeIn.start();
    }

    private void animateParticles() {
        for (int i = 0; i < particles.length; i++) {
            final View particle = particles[i];

            // Random floating animation for each particle
            ObjectAnimator floatX = ObjectAnimator.ofFloat(particle, "translationX",
                    0f, (float) (Math.random() * 40 - 20));
            ObjectAnimator floatY = ObjectAnimator.ofFloat(particle, "translationY",
                    0f, (float) (Math.random() * 60 - 30));
            ObjectAnimator fade = ObjectAnimator.ofFloat(particle, "alpha",
                    0.3f, 0.8f, 0.3f);
            ObjectAnimator scale = ObjectAnimator.ofFloat(particle, "scaleX", 1f, 1.5f, 1f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(particle, "scaleY", 1f, 1.5f, 1f);

            // Set repeat properties on individual animators
            floatX.setRepeatCount(ValueAnimator.INFINITE);
            floatX.setRepeatMode(ValueAnimator.REVERSE);
            floatY.setRepeatCount(ValueAnimator.INFINITE);
            floatY.setRepeatMode(ValueAnimator.REVERSE);
            fade.setRepeatCount(ValueAnimator.INFINITE);
            fade.setRepeatMode(ValueAnimator.REVERSE);
            scale.setRepeatCount(ValueAnimator.INFINITE);
            scale.setRepeatMode(ValueAnimator.REVERSE);
            scaleY.setRepeatCount(ValueAnimator.INFINITE);
            scaleY.setRepeatMode(ValueAnimator.REVERSE);

            AnimatorSet particleSet = new AnimatorSet();
            particleSet.playTogether(floatX, floatY, fade, scale, scaleY);
            particleSet.setDuration(3000 + (int) (Math.random() * 2000)); // Random duration
            particleSet.setInterpolator(new AccelerateDecelerateInterpolator());

            // Start each particle animation with random delay
            new Handler().postDelayed(particleSet::start, (int) (Math.random() * 1000));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up any running animations
        if (appLogo != null) {
            appLogo.clearAnimation();
        }
    }
}