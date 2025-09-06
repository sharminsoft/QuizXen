package com.suitexen.quizxen.Activitys;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.appbar.MaterialToolbar;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.utils.SoundManager;
import com.suitexen.quizxen.utils.NotificationManager;

public class SettingsActivity extends AppCompatActivity {

    private TextView currentLanguageText;
    private SwitchMaterial soundVibrationSwitch;
    private SwitchMaterial notificationsSwitch;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "app_preferences";
    private static final String LANGUAGE_KEY = "selected_language";
    private static final String THEME_KEY = "dark_theme";
    private static final String SOUND_KEY = "sound_enabled";
    private static final String NOTIFICATIONS_KEY = "notifications_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupToolbar();
        loadPreferences();
        setupClickListeners();
    }

    private void initViews() {
        currentLanguageText = findViewById(R.id.current_language);

        soundVibrationSwitch = findViewById(R.id.sound_vibration_switch);
        notificationsSwitch = findViewById(R.id.notifications_switch);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadPreferences() {
        // Load language preference
        String selectedLanguage = sharedPreferences.getString(LANGUAGE_KEY, "English");
        currentLanguageText.setText(selectedLanguage);

        // Load theme preference
        boolean isDarkTheme = sharedPreferences.getBoolean(THEME_KEY, false);

        // Load sound preference
        boolean isSoundEnabled = sharedPreferences.getBoolean(SOUND_KEY, true);
        soundVibrationSwitch.setChecked(isSoundEnabled);

        // Load notifications preference
        boolean isNotificationsEnabled = sharedPreferences.getBoolean(NOTIFICATIONS_KEY, true);
        notificationsSwitch.setChecked(isNotificationsEnabled);
    }

    private void setupClickListeners() {
        // Language selection
        findViewById(R.id.language_setting).setOnClickListener(v -> showLanguageBottomSheet());

        // Sound & Vibration switch
        soundVibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(SOUND_KEY, isChecked);
            editor.apply();

            // Update sound manager
            SoundManager.getInstance(this).setSoundEnabled(isChecked);
        });

        // Notifications switch
        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(NOTIFICATIONS_KEY, isChecked);
            editor.apply();

            // Update notification manager
            NotificationManager.getInstance(this).setNotificationsEnabled(isChecked);
        });

        // Contact support
        findViewById(R.id.contact_support).setOnClickListener(v -> showContactSupportBottomSheet());

        // Rate us
        findViewById(R.id.rate_us).setOnClickListener(v -> openPlayStore());

        // Terms & Conditions
        findViewById(R.id.terms_conditions).setOnClickListener(v -> {
            // Open terms and conditions activity or web page
            // Intent intent = new Intent(this, TermsConditionsActivity.class);
            // startActivity(intent);
        });
    }

    private void showLanguageBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_language, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Language options
        LinearLayout englishOption = bottomSheetView.findViewById(R.id.language_english);


        englishOption.setOnClickListener(v -> {
            selectLanguage("English");
            bottomSheetDialog.dismiss();
        });


        bottomSheetDialog.show();
    }

    private void selectLanguage(String language) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(LANGUAGE_KEY, language);
        editor.apply();

        currentLanguageText.setText(language);
    }

    private void showContactSupportBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_contact_support, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        LinearLayout emailOption = bottomSheetView.findViewById(R.id.contact_email);
        LinearLayout bugReportOption = bottomSheetView.findViewById(R.id.report_bug);
        LinearLayout feedbackOption = bottomSheetView.findViewById(R.id.send_feedback);

        emailOption.setOnClickListener(v -> {
            sendEmail("General Support", "");
            bottomSheetDialog.dismiss();
        });

        bugReportOption.setOnClickListener(v -> {
            sendEmail("Bug Report", "Please describe the bug you encountered:\n\n");
            bottomSheetDialog.dismiss();
        });

        feedbackOption.setOnClickListener(v -> {
            sendEmail("App Feedback", "Please share your feedback:\n\n");
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.show();
    }

    private void sendEmail(String subject, String body) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:support@yourapp.com"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        } catch (android.content.ActivityNotFoundException ex) {
            // Handle case where no email app is available
        }
    }

    private void openPlayStore() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + getPackageName())));
        } catch (android.content.ActivityNotFoundException ex) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
        }
    }
}