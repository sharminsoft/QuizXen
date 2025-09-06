package com.suitexen.quizxen.utils;

import android.app.NotificationChannel;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.suitexen.quizxen.R;
import com.suitexen.quizxen.Activitys.MainActivity;

import java.util.concurrent.atomic.AtomicInteger;

public class NotificationManager {
    private static NotificationManager instance;
    private Context context;
    private NotificationManagerCompat notificationManager;
    private SharedPreferences sharedPreferences;
    private boolean notificationsEnabled = true;
    private final AtomicInteger notificationIdCounter = new AtomicInteger(1000);

    private static final String PREFS_NAME = "app_preferences";
    private static final String NOTIFICATIONS_KEY = "notifications_enabled";
    private static final String TAG = "NotificationManager";

    // Notification channels
    private static final String CHANNEL_GENERAL = "general_notifications";
    private static final String CHANNEL_QUIZ = "quiz_notifications";
    private static final String CHANNEL_REMINDER = "reminder_notifications";
    private static final String CHANNEL_ACHIEVEMENT = "achievement_notifications";

    private NotificationManager(Context context) {
        this.context = context.getApplicationContext();
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.notificationsEnabled = sharedPreferences.getBoolean(NOTIFICATIONS_KEY, true);
        this.notificationManager = NotificationManagerCompat.from(context);

        createNotificationChannels();
    }

    public static synchronized NotificationManager getInstance(Context context) {
        if (instance == null) {
            instance = new NotificationManager(context);
        }
        return instance;
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // General notifications channel
            NotificationChannel generalChannel = new NotificationChannel(
                    CHANNEL_GENERAL,
                    "General Notifications",
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
            );
            generalChannel.setDescription("General app notifications");

            // Quiz notifications channel
            NotificationChannel quizChannel = new NotificationChannel(
                    CHANNEL_QUIZ,
                    "Quiz Notifications",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            quizChannel.setDescription("Quiz related notifications");

            // Reminder notifications channel
            NotificationChannel reminderChannel = new NotificationChannel(
                    CHANNEL_REMINDER,
                    "Reminder Notifications",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            reminderChannel.setDescription("Daily quiz reminders");

            // Achievement notifications channel
            NotificationChannel achievementChannel = new NotificationChannel(
                    CHANNEL_ACHIEVEMENT,
                    "Achievement Notifications",
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
            );
            achievementChannel.setDescription("Achievement and milestone notifications");

            android.app.NotificationManager systemNotificationManager =
                    (android.app.NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

            if (systemNotificationManager != null) {
                systemNotificationManager.createNotificationChannel(generalChannel);
                systemNotificationManager.createNotificationChannel(quizChannel);
                systemNotificationManager.createNotificationChannel(reminderChannel);
                systemNotificationManager.createNotificationChannel(achievementChannel);
            }
        }
    }

    public void setNotificationsEnabled(boolean enabled) {
        this.notificationsEnabled = enabled;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(NOTIFICATIONS_KEY, enabled);
        editor.apply();

        // Cancel all existing notifications if disabled
        if (!enabled) {
            cancelAllNotifications();
        }
    }

    public boolean areNotificationsEnabled() {
        return notificationsEnabled;
    }

    // Show general notification
    public void showGeneralNotification(String title, String message) {
        if (!notificationsEnabled) {
            return;
        }

        showNotification(CHANNEL_GENERAL, title, message, null);
    }

    // Show quiz completion notification
    public void showQuizCompletedNotification(String quizName, int score, int totalQuestions) {
        if (!notificationsEnabled) {
            return;
        }

        String title = "Quiz Completed!";
        String message = String.format("You scored %d out of %d in %s", score, totalQuestions, quizName);

        showNotification(CHANNEL_QUIZ, title, message, null);
    }

    // Show daily reminder notification
    public void showDailyReminderNotification() {
        if (!notificationsEnabled) {
            return;
        }

        String title = "Ready for Today's Quiz?";
        String message = "Test your knowledge with new questions!";

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        showNotification(CHANNEL_REMINDER, title, message, intent);
    }

    // Show achievement notification
    public void showAchievementNotification(String achievementTitle, String description) {
        if (!notificationsEnabled) {
            return;
        }

        String title = "Achievement Unlocked!";
        String message = achievementTitle + ": " + description;

        showNotification(CHANNEL_ACHIEVEMENT, title, message, null);
    }

    // Show streak notification
    public void showStreakNotification(int streakDays) {
        if (!notificationsEnabled) {
            return;
        }

        String title = "Amazing Streak!";
        String message = String.format("You've been playing for %d days straight!", streakDays);

        showNotification(CHANNEL_ACHIEVEMENT, title, message, null);
    }

    // Show high score notification
    public void showHighScoreNotification(String category, int newScore) {
        if (!notificationsEnabled) {
            return;
        }

        String title = "New High Score!";
        String message = String.format("You achieved %d points in %s category!", newScore, category);

        showNotification(CHANNEL_ACHIEVEMENT, title, message, null);
    }

    // Private method to show notification
    private void showNotification(String channelId, String title, String message, Intent intent) {
        try {
            int notificationId = notificationIdCounter.getAndIncrement();

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_notification) // আপনার নিজের icon ব্যবহার করুন
                    .setContentTitle(title)
                    .setContentText(message)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

            // Set large icon if available
            try {
                builder.setLargeIcon(BitmapFactory.decodeResource(
                        context.getResources(), R.drawable.ic_launcher_foreground));
            } catch (Exception e) {
                Log.w(TAG, "Large icon not found");
            }

            // Set pending intent if provided
            if (intent != null) {
                PendingIntent pendingIntent = PendingIntent.getActivity(
                        context,
                        notificationId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                builder.setContentIntent(pendingIntent);
            } else {
                // Default intent to open main activity
                Intent defaultIntent = new Intent(context, MainActivity.class);
                defaultIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                PendingIntent defaultPendingIntent = PendingIntent.getActivity(
                        context,
                        notificationId,
                        defaultIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                builder.setContentIntent(defaultPendingIntent);
            }

            // Show notification
            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                notificationManager.notify(notificationId, builder.build());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error showing notification: " + e.getMessage());
        }
    }

    // Cancel specific notification
    public void cancelNotification(int notificationId) {
        notificationManager.cancel(notificationId);
    }

    // Cancel all notifications
    public void cancelAllNotifications() {
        notificationManager.cancelAll();
    }

    // Check if notification permission is granted
    public boolean isNotificationPermissionGranted() {
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }
}