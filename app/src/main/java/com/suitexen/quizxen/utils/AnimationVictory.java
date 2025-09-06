package com.suitexen.quizxen.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Random;

public class AnimationVictory {

    private Activity activity;

    public AnimationVictory(Activity activity) {
        this.activity = activity;
    }

    /**
     * Shows victory animation with particles, confetti, and stars
     */
    public void showVictoryAnimation() {
        // Create a transparent overlay for the animation
        FrameLayout animationContainer = new FrameLayout(activity);
        animationContainer.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        animationContainer.setBackgroundColor(Color.TRANSPARENT);
        animationContainer.setClickable(false);
        animationContainer.setFocusable(false);

        // Add to root view
        ViewGroup rootView = (ViewGroup) activity.findViewById(android.R.id.content);
        rootView.addView(animationContainer);

        // Create multiple particle elements
        createParticleElements(animationContainer);

        // Remove animation container after animation completes
        new Handler().postDelayed(() -> {
            if (animationContainer.getParent() != null) {
                rootView.removeView(animationContainer);
            }
        }, 4000); // 4 seconds total animation
    }

    private void createParticleElements(FrameLayout container) {
        Random random = new Random();
        int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = activity.getResources().getDisplayMetrics().heightPixels;

        // Create different types of particles
        for (int i = 0; i < 50; i++) {
            // Create spark particles
            createSparkParticle(container, random, screenWidth, screenHeight);
        }

        for (int i = 0; i < 30; i++) {
            // Create confetti particles
            createConfettiParticle(container, random, screenWidth, screenHeight);
        }

        for (int i = 0; i < 20; i++) {
            // Create star particles
            createStarParticle(container, random, screenWidth, screenHeight);
        }
    }

    private void createSparkParticle(FrameLayout container, Random random, int screenWidth, int screenHeight) {
        View sparkView = new View(activity);
        int size = 8 + random.nextInt(12); // 8-20px size

        // Create circular drawable
        GradientDrawable sparkDrawable = new GradientDrawable();
        sparkDrawable.setShape(GradientDrawable.OVAL);
        sparkDrawable.setColor(getSparkColor(random));
        sparkView.setBackground(sparkDrawable);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        sparkView.setLayoutParams(params);

        // Random starting position (from edges)
        float startX, startY;
        int edge = random.nextInt(4);
        switch (edge) {
            case 0: // Top
                startX = random.nextFloat() * screenWidth;
                startY = -size;
                break;
            case 1: // Right
                startX = screenWidth + size;
                startY = random.nextFloat() * screenHeight;
                break;
            case 2: // Bottom
                startX = random.nextFloat() * screenWidth;
                startY = screenHeight + size;
                break;
            default: // Left
                startX = -size;
                startY = random.nextFloat() * screenHeight;
                break;
        }

        sparkView.setX(startX);
        sparkView.setY(startY);
        container.addView(sparkView);

        //Animate towards center and then bounce out
        animateSparkParticle(sparkView, startX, startY, screenWidth, screenHeight, random);


    }

    private void createConfettiParticle(FrameLayout container, Random random, int screenWidth, int screenHeight) {
        View confettiView = new View(activity);
        int width = 15 + random.nextInt(10); // 15-25px width
        int height = 25 + random.nextInt(15); // 25-40px height

        // Create rectangular drawable
        GradientDrawable confettiDrawable = new GradientDrawable();
        confettiDrawable.setShape(GradientDrawable.RECTANGLE);
        confettiDrawable.setColor(getConfettiColor(random));
        confettiDrawable.setCornerRadius(4f);
        confettiView.setBackground(confettiDrawable);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        confettiView.setLayoutParams(params);

        // Start from top of screen
        float startX = random.nextFloat() * screenWidth;
        float startY = -height;

        confettiView.setX(startX);
        confettiView.setY(startY);
        container.addView(confettiView);

        // Animate falling down with rotation
        animateConfettiParticle(confettiView, startX, startY, screenWidth, screenHeight, random);
    }

    private void createStarParticle(FrameLayout container, Random random, int screenWidth, int screenHeight) {
        TextView starView = new TextView(activity);
        int size = 20 + random.nextInt(15); // 20-35px size

        starView.setText("★");
        starView.setTextSize(size);
        starView.setTextColor(getStarColor(random));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        starView.setLayoutParams(params);

        // Random starting position
        float startX = random.nextFloat() * screenWidth;
        float startY = random.nextFloat() * screenHeight;

        starView.setX(startX);
        starView.setY(startY);
        starView.setAlpha(0f);
        starView.setScaleX(0f);
        starView.setScaleY(0f);
        container.addView(starView);

        // Animate star appearance and movement
        animateStarParticle(starView, startX, startY, screenWidth, screenHeight, random);
    }

    private void animateSparkParticle(View sparkView, float startX, float startY,
                                      int screenWidth, int screenHeight, Random random) {

        float centerX = screenWidth / 2f;
        float centerY = screenHeight / 2f;

        // Phase 1: Move towards center
        ValueAnimator toCenter = ValueAnimator.ofFloat(0f, 1f);
        toCenter.setDuration(800 + random.nextInt(400)); // 800-1200ms
        toCenter.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            float currentX = startX + (centerX - startX) * progress;
            float currentY = startY + (centerY - startY) * progress;
            sparkView.setX(currentX);
            sparkView.setY(currentY);
            sparkView.setAlpha(1f - progress * 0.3f); // Slight fade
        });

        // Phase 2: Bounce out
        ValueAnimator bounceOut = ValueAnimator.ofFloat(0f, 1f);
        bounceOut.setDuration(1000 + random.nextInt(500)); // 1000-1500ms
        bounceOut.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            float targetX = centerX + (random.nextFloat() - 0.5f) * screenWidth * 2;
            float targetY = centerY + (random.nextFloat() - 0.5f) * screenHeight * 2;

            float currentX = centerX + (targetX - centerX) * progress;
            float currentY = centerY + (targetY - centerY) * progress;

            sparkView.setX(currentX);
            sparkView.setY(currentY);
            sparkView.setAlpha((1f - progress) * 0.7f);
            sparkView.setScaleX(1f + progress * 0.5f);
            sparkView.setScaleY(1f + progress * 0.5f);
        });

        // Chain animations
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(bounceOut).after(toCenter);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                ((ViewGroup) sparkView.getParent()).removeView(sparkView);
            }
        });
        animatorSet.start();
    }

    private void animateConfettiParticle(View confettiView, float startX, float startY,
                                         int screenWidth, int screenHeight, Random random) {

        float endY = screenHeight + 100;
        float swayAmount = 100 + random.nextInt(100); // 100-200px sway

        ValueAnimator fallAnimator = ValueAnimator.ofFloat(0f, 1f);
        fallAnimator.setDuration(2000 + random.nextInt(1000)); // 2-3 seconds
        fallAnimator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();

            // Falling motion
            float currentY = startY + (endY - startY) * progress;

            // Swaying motion (sine wave)
            float swayOffset = (float) (Math.sin(progress * Math.PI * 4) * swayAmount * (1 - progress));
            float currentX = startX + swayOffset;

            confettiView.setX(currentX);
            confettiView.setY(currentY);

            // Rotation
            confettiView.setRotation(progress * 360 * 2); // 2 full rotations

            // Fade out towards end
            if (progress > 0.8f) {
                confettiView.setAlpha(1f - (progress - 0.8f) * 5f);
            }
        });

        fallAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        fallAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                ((ViewGroup) confettiView.getParent()).removeView(confettiView);
            }
        });
        fallAnimator.start();
    }

    private void animateStarParticle(View starView, float startX, float startY,
                                     int screenWidth, int screenHeight, Random random) {

        // Phase 1: Appear and grow
        ValueAnimator appearAnimator = ValueAnimator.ofFloat(0f, 1f);
        appearAnimator.setDuration(500 + random.nextInt(300)); // 500-800ms
        appearAnimator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            starView.setAlpha(progress);
            starView.setScaleX(progress);
            starView.setScaleY(progress);
            starView.setRotation(progress * 180);
        });

        // Phase 2: Float and twinkle
        ValueAnimator floatAnimator = ValueAnimator.ofFloat(0f, 1f);
        floatAnimator.setDuration(1500 + random.nextInt(1000)); // 1.5-2.5 seconds
        floatAnimator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();

            // Floating motion
            float floatY = startY + (float) (Math.sin(progress * Math.PI * 2) * 50);
            float floatX = startX + (float) (Math.cos(progress * Math.PI * 2) * 30);

            starView.setX(floatX);
            starView.setY(floatY);

            // Twinkling effect
            float twinkle = 0.5f + 0.5f * (float) Math.abs(Math.sin(progress * Math.PI * 8));
            starView.setAlpha(twinkle);

            // Gentle rotation
            starView.setRotation(180 + progress * 180);
        });

        // Phase 3: Fade out
        ValueAnimator fadeAnimator = ValueAnimator.ofFloat(1f, 0f);
        fadeAnimator.setDuration(800);
        fadeAnimator.addUpdateListener(animation -> {
            float alpha = (float) animation.getAnimatedValue();
            starView.setAlpha(alpha);
            starView.setScaleX(alpha);
            starView.setScaleY(alpha);
        });

        // Chain animations
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.play(appearAnimator).before(floatAnimator);
        animatorSet.play(floatAnimator).before(fadeAnimator);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                ((ViewGroup) starView.getParent()).removeView(starView);
            }
        });
        animatorSet.start();
    }

    private int getSparkColor(Random random) {
        int[] colors = {
                Color.rgb(255, 215, 0),   // Gold
                Color.rgb(255, 165, 0),   // Orange
                Color.rgb(255, 255, 0),   // Yellow
                Color.rgb(255, 20, 147),  // Deep Pink
                Color.rgb(0, 191, 255),   // Deep Sky Blue
                Color.rgb(50, 205, 50)    // Lime Green
        };
        return colors[random.nextInt(colors.length)];
    }

    private int getConfettiColor(Random random) {
        int[] colors = {
                Color.rgb(255, 0, 128),   // Hot Pink
                Color.rgb(128, 0, 255),   // Purple
                Color.rgb(0, 255, 128),   // Spring Green
                Color.rgb(255, 128, 0),   // Orange
                Color.rgb(0, 128, 255),   // Blue
                Color.rgb(255, 255, 0),   // Yellow
                Color.rgb(255, 0, 0),     // Red
                Color.rgb(0, 255, 255)    // Cyan
        };
        return colors[random.nextInt(colors.length)];
    }

    private int getStarColor(Random random) {
        int[] colors = {
                Color.rgb(255, 215, 0),   // Gold
                Color.rgb(255, 255, 255), // White
                Color.rgb(255, 192, 203), // Pink
                Color.rgb(173, 216, 230), // Light Blue
                Color.rgb(144, 238, 144)  // Light Green
        };
        return colors[random.nextInt(colors.length)];
    }
}