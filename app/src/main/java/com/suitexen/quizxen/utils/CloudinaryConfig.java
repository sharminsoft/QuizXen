package com.suitexen.quizxen.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.UploadCallback;

import java.util.HashMap;
import java.util.Map;

public class CloudinaryConfig {
    private static final String TAG = "CloudinaryConfig";
    private static boolean isInitialized = false;

    // Replace these with your actual Cloudinary credentials
    private static final String CLOUD_NAME = "your_cloud_name";
    private static final String API_KEY = "your_api_key";
    private static final String API_SECRET = "your_api_secret";

    public static void initialize(Context context) {
        if (!isInitialized) {
            try {
                Map<String, String> config = new HashMap<>();
                config.put("cloud_name", CLOUD_NAME);
                config.put("api_key", API_KEY);
                config.put("api_secret", API_SECRET);

                MediaManager.init(context, config);
                isInitialized = true;
                Log.d(TAG, "Cloudinary initialized successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error initializing Cloudinary: " + e.getMessage());
            }
        }
    }

    public static void uploadProfileImage(String userId, Uri imageUri, UploadCallback callback) {
        if (!isInitialized) {
            Log.e(TAG, "Cloudinary not initialized");
            return;
        }

        try {
            // Create upload options
            Map<String, Object> options = new HashMap<>();
            options.put("folder", "Quizzles"); // Create Quizzles folder
            options.put("public_id", userId); // Use userId as filename
            options.put("overwrite", true); // Overwrite existing image
            options.put("resource_type", "image");
            options.put("transformation", "c_fill,w_400,h_400,q_auto,f_auto"); // Optimize image

            // Upload to Cloudinary
            MediaManager.get().upload(imageUri)
                    .options(options)
                    .callback(callback)
                    .dispatch();

        } catch (Exception e) {
            Log.e(TAG, "Error uploading image: " + e.getMessage());
        }
    }

    public static String getProfileImageUrl(String userId) {
        if (userId == null || userId.isEmpty()) {
            return null;
        }

        // Generate optimized URL for profile image
        return "https://res.cloudinary.com/" + CLOUD_NAME + "/image/upload/c_fill,w_400,h_400,q_auto,f_auto/Quizzles/" + userId;
    }

    public static boolean isInitialized() {
        return isInitialized;
    }
}