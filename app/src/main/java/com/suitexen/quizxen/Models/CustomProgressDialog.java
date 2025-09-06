package com.suitexen.quizxen.Models;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.suitexen.quizxen.R;

public class CustomProgressDialog {

    private Dialog dialog;
    private Context context;
    private TextView titleText, statusText, progressText;
    private ProgressBar horizontalProgress;
    private ImageView quizIcon;
    private View dot1, dot2, dot3;
    private Handler animationHandler;
    private boolean isAnimating = false;

    // Animation states
    private String[] statusMessages = {
            "Creating amazing questions for you...",
            "Searching for perfect images...",
            "Adding final touches...",
            "Almost ready to quiz!"
    };

    private int currentMessageIndex = 0;
    private int currentProgress = 0;

    public CustomProgressDialog(Context context) {
        this.context = context;
        this.animationHandler = new Handler(Looper.getMainLooper());
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_custom_progress, null);
        dialog.setContentView(dialogView);

        // Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Initialize views
        titleText = dialogView.findViewById(R.id.titleText);
        statusText = dialogView.findViewById(R.id.statusText);
        progressText = dialogView.findViewById(R.id.progressText);
        horizontalProgress = dialogView.findViewById(R.id.horizontalProgress);
        quizIcon = dialogView.findViewById(R.id.quizIcon);
        dot1 = dialogView.findViewById(R.id.dot1);
        dot2 = dialogView.findViewById(R.id.dot2);
        dot3 = dialogView.findViewById(R.id.dot3);

        // Set dialog properties
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
    }

    public void show() {
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
            startAnimations();
        }
    }

    public void hide() {
        stopAnimations();
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    public void updateProgress(int progress) {
        updateProgress(progress, null);
    }

    public void updateProgress(int progress, String message) {
        if (dialog != null && dialog.isShowing()) {
            currentProgress = Math.min(progress, 100);

            animationHandler.post(() -> {
                // Update progress bar
                horizontalProgress.setProgress(currentProgress);
                progressText.setText(currentProgress + "%");

                // Update message if provided
                if (message != null && !message.isEmpty()) {
                    statusText.setText(message);
                    animateTextChange(statusText);
                }

                // Update icon animation based on progress
                if (currentProgress >= 100) {
                    showCompletionAnimation();
                }
            });
        }
    }

    public void setTitle(String title) {
        if (titleText != null) {
            titleText.setText(title);
        }
    }

    public void setMessage(String message) {
        if (statusText != null) {
            statusText.setText(message);
            animateTextChange(statusText);
        }
    }

    private void startAnimations() {
        isAnimating = true;

        // Start icon pulse animation
        startIconPulseAnimation();

        // Start dots animation
        startDotsAnimation();

        // Start message rotation
        startMessageRotation();

        // Start progress simulation
        startProgressSimulation();
    }

    private void stopAnimations() {
        isAnimating = false;
        if (animationHandler != null) {
            animationHandler.removeCallbacksAndMessages(null);
        }
    }

    private void startIconPulseAnimation() {
        if (!isAnimating || quizIcon == null) return;

        ScaleAnimation scaleUp = new ScaleAnimation(
                1.0f, 1.2f, 1.0f, 1.2f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        scaleUp.setDuration(1000);
        scaleUp.setRepeatMode(Animation.REVERSE);
        scaleUp.setRepeatCount(Animation.INFINITE);

        quizIcon.startAnimation(scaleUp);
    }

    private void startDotsAnimation() {
        if (!isAnimating) return;

        animationHandler.post(new Runnable() {
            int currentDot = 0;

            @Override
            public void run() {
                if (!isAnimating) return;

                // Reset all dots
                resetDotAlpha();

                // Animate current dot
                View[] dots = {dot1, dot2, dot3};
                if (currentDot < dots.length && dots[currentDot] != null) {
                    animateDot(dots[currentDot]);
                }

                currentDot = (currentDot + 1) % 3;
                animationHandler.postDelayed(this, 500);
            }
        });
    }

    private void resetDotAlpha() {
        if (dot1 != null) dot1.setAlpha(0.3f);
        if (dot2 != null) dot2.setAlpha(0.3f);
        if (dot3 != null) dot3.setAlpha(0.3f);
    }

    private void animateDot(View dot) {
        if (dot == null) return;

        dot.animate()
                .alpha(1.0f)
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(200)
                .withEndAction(() -> {
                    if (dot != null) {
                        dot.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(200)
                                .start();
                    }
                })
                .start();
    }

    private void startMessageRotation() {
        if (!isAnimating) return;

        animationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isAnimating || statusText == null) return;

                currentMessageIndex = (currentMessageIndex + 1) % statusMessages.length;
                statusText.setText(statusMessages[currentMessageIndex]);
                animateTextChange(statusText);

                animationHandler.postDelayed(this, 3000);
            }
        }, 3000);
    }

    private void startProgressSimulation() {
        if (!isAnimating) return;

        animationHandler.post(new Runnable() {
            @Override
            public void run() {
                if (!isAnimating || currentProgress >= 100) return;

                // Simulate gradual progress increase
                int increment = (int) (Math.random() * 3) + 1;
                currentProgress = Math.min(currentProgress + increment, 95); // Don't complete automatically

                horizontalProgress.setProgress(currentProgress);
                progressText.setText(currentProgress + "%");

                animationHandler.postDelayed(this, 800);
            }
        });
    }

    private void animateTextChange(TextView textView) {
        if (textView == null) return;

        // Crossfade animation instead of fade out/in
        textView.animate()
                .alpha(0.7f)
                .setDuration(75)
                .withEndAction(() -> {
                    if (textView != null) {
                        textView.animate()
                                .alpha(1.0f)
                                .setDuration(75)
                                .start();
                    }
                })
                .start();
    }

    private void showCompletionAnimation() {
        if (quizIcon == null) return;

        // Stop current animations
        quizIcon.clearAnimation();

        // Show completion animation
        ScaleAnimation completionAnim = new ScaleAnimation(
                1.0f, 1.5f, 1.0f, 1.5f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        completionAnim.setDuration(500);
        completionAnim.setRepeatMode(Animation.REVERSE);
        completionAnim.setRepeatCount(1);

        quizIcon.startAnimation(completionAnim);

        // Update final message
        if (statusText != null) {
            statusText.setText("Quiz ready! Let's start!");
            animateTextChange(statusText);
        }
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }
}