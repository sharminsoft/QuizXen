package com.suitexen.quizxen.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static SoundManager instance;
    private Context context;
    private SoundPool soundPool;
    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;
    private boolean soundEnabled = true;
    private Map<String, Integer> soundMap;
    private SharedPreferences sharedPreferences;

    private static final String PREFS_NAME = "app_preferences";
    private static final String SOUND_KEY = "sound_enabled";
    private static final String TAG = "SoundManager";
    
    

    private SoundManager(Context context) {
        this.context = context.getApplicationContext();
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.soundEnabled = sharedPreferences.getBoolean(SOUND_KEY, true);
        this.soundMap = new HashMap<>();

        initializeSoundPool();
        initializeVibrator();
    }

    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new SoundManager(context);
        }
        return instance;
    }

    private void initializeSoundPool() {
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .build();
    }

    private void initializeVibrator() {
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(SOUND_KEY, enabled);
        editor.apply();

        // Stop any playing sounds if disabled
        if (!enabled) {
            stopAllSounds();
        }
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    // Load sound from raw resource
    public void loadSound(String soundName, int rawResourceId) {
        if (soundPool != null) {
            int soundId = soundPool.load(context, rawResourceId, 1);
            soundMap.put(soundName, soundId);
        }
    }

    // Play short sound effect
    public void playSound(String soundName) {
        if (!soundEnabled || soundPool == null) {
            return;
        }

        Integer soundId = soundMap.get(soundName);
        if (soundId != null) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            float volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            float maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            float volumePercent = volume / maxVolume;

            soundPool.play(soundId, volumePercent, volumePercent, 1, 0, 1f);
        }
    }

    // Play longer audio using MediaPlayer
    public void playLongSound(int rawResourceId) {
        if (!soundEnabled) {
            return;
        }

        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = MediaPlayer.create(context, rawResourceId);
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });
                mediaPlayer.start();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error playing long sound: " + e.getMessage());
        }
    }

    // Vibrate device
    public void vibrate(long milliseconds) {
        if (!soundEnabled || vibrator == null) {
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(milliseconds);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error vibrating: " + e.getMessage());
        }
    }

    // Vibrate with pattern
    public void vibratePattern(long[] pattern) {
        if (!soundEnabled || vibrator == null) {
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error vibrating pattern: " + e.getMessage());
        }
    }

    // Stop all sounds
    public void stopAllSounds() {
        if (soundPool != null) {
            soundPool.autoPause();
        }

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (vibrator != null) {
            vibrator.cancel();
        }
    }

    // Common sound effects for quiz app
    public void playCorrectAnswer() {
        playSound("correct");
        vibrate(100); // Short vibration for correct answer
    }

    public void playWrongAnswer() {
        playSound("wrong");
        vibratePattern(new long[]{0, 200, 100, 200}); // Double vibration for wrong answer
    }

    public void playButtonClick() {
        playSound("click");
        vibrate(50); // Very short vibration for button click
    }

    public void playGameComplete() {
        playSound("complete");
        vibratePattern(new long[]{0, 100, 50, 100, 50, 300}); // Victory vibration pattern
    }

    public void playTimeWarning() {
        playSound("warning");
        vibratePattern(new long[]{0, 150, 50, 150}); // Urgent vibration pattern
    }

    // Clean up resources
    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        soundMap.clear();
    }
}