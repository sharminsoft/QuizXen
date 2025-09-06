package com.suitexen.quizxen.Activitys;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.suitexen.quizxen.R;
import com.suitexen.quizxen.SignupSignIn.SigninActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final int TARGET_SIZE_KB = 200; // Target size in KB
    private static final int MAX_WIDTH = 800; // Maximum width for compression
    private static final int MAX_HEIGHT = 800; // Maximum height for compression

    // UI Components
    private ImageView btnBack;
    private CircleImageView profileImage;
    private TextView tvUserName, tvlevelValue, tvQuizCompletedValue, tvTotalPointsValue;
    private CardView cardPersonalInfo, cardQuizHistory, cardFavourites, cardSettings,
            cardRecommended, cardLogout;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String currentUserId;

    // User data variables
    private String currentUsername;
    private String userEmail;
    private String userCreatedAt;
    private String profileImageUrl;

    // Bottom Sheet Dialog
    private BottomSheetDialog bottomSheetDialog;
    private CircleImageView bsProfileImage;

    // Image selection and upload
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Uri selectedImageUri;
    private boolean isUploadingImage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeCloudinary();
        initializeViews();
        initializeFirebase();
        setupImagePickerLauncher();
        setupClickListeners();
        loadUserData();
    }

    private void initializeCloudinary() {
        try {
            // Initialize Cloudinary with your credentials
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "dciejz4v7"); // Replace with your cloud name
            config.put("api_key", "953289165891663"); // Replace with your API key
            config.put("api_secret", "dqgpI1_bz_HGly3GqYiGYEmEGok"); // Replace with your API secret

            MediaManager.init(this, config);
            Log.d(TAG, "Cloudinary initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Cloudinary: " + e.getMessage());
        }
    }

    private void setupImagePickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            selectedImageUri = result.getData().getData();
                            if (selectedImageUri != null) {
                                // Show selected image in bottom sheet
                                if (bsProfileImage != null) {
                                    Glide.with(ProfileActivity.this)
                                            .load(selectedImageUri)
                                            .into(bsProfileImage);
                                }

                                // Compress and upload image to Cloudinary
                                compressAndUploadImage(selectedImageUri);
                            }
                        }
                    }
                }
        );
    }

    private void compressAndUploadImage(Uri imageUri) {
        if (currentUserId == null) {
            showToast("User not authenticated");
            return;
        }

        isUploadingImage = true;
        showToast("Compressing image...");

        // Run compression in background thread
        new Thread(() -> {
            try {
                // Compress the image
                File compressedFile = compressImage(imageUri);
                if (compressedFile != null) {
                    // Upload the compressed image
                    runOnUiThread(() -> {
                        showToast("Uploading compressed image...");
                        uploadCompressedImageToCloudinary(compressedFile);
                    });
                } else {
                    runOnUiThread(() -> {
                        isUploadingImage = false;
                        showToast("Failed to compress image. Please try again.");
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in compression process: " + e.getMessage());
                runOnUiThread(() -> {
                    isUploadingImage = false;
                    showToast("Error processing image. Please try again.");
                });
            }
        }).start();
    }

    private File compressImage(Uri imageUri) {
        try {
            // Get input stream from URI
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Log.e(TAG, "Unable to open input stream from URI");
                return null;
            }

            // Decode the image
            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (originalBitmap == null) {
                Log.e(TAG, "Failed to decode bitmap from URI");
                return null;
            }

            // Handle image rotation based on EXIF data
            Bitmap rotatedBitmap = handleImageRotation(imageUri, originalBitmap);

            // Resize the bitmap if it's too large
            Bitmap resizedBitmap = resizeBitmap(rotatedBitmap, MAX_WIDTH, MAX_HEIGHT);

            // Compress the image to target size
            File compressedFile = compressBitmapToFile(resizedBitmap, TARGET_SIZE_KB);

            // Clean up bitmaps
            if (originalBitmap != rotatedBitmap) {
                originalBitmap.recycle();
            }
            if (rotatedBitmap != resizedBitmap) {
                rotatedBitmap.recycle();
            }
            resizedBitmap.recycle();

            return compressedFile;

        } catch (Exception e) {
            Log.e(TAG, "Error compressing image: " + e.getMessage());
            return null;
        }
    }

    private Bitmap handleImageRotation(Uri imageUri, Bitmap bitmap) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) return bitmap;

            ExifInterface exif = new ExifInterface(inputStream);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
            inputStream.close();

            Matrix matrix = new Matrix();
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270);
                    break;
                default:
                    return bitmap; // No rotation needed
            }

            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);

        } catch (IOException e) {
            Log.e(TAG, "Error handling image rotation: " + e.getMessage());
            return bitmap;
        }
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        // Calculate scaling ratio
        float scaleWidth = ((float) maxWidth) / width;
        float scaleHeight = ((float) maxHeight) / height;
        float scale = Math.min(scaleWidth, scaleHeight);

        // If no scaling needed, return original
        if (scale >= 1.0f) {
            return bitmap;
        }

        // Calculate new dimensions
        int newWidth = Math.round(width * scale);
        int newHeight = Math.round(height * scale);

        // Create scaled bitmap
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    private File compressBitmapToFile(Bitmap bitmap, int targetSizeKB) {
        try {
            // Create temporary file
            File tempFile = File.createTempFile("compressed_profile_", ".jpg", getCacheDir());

            // Start with high quality
            int quality = 90;
            int targetSizeBytes = targetSizeKB * 1024;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

            // Reduce quality until we reach target size
            while (baos.toByteArray().length > targetSizeBytes && quality > 10) {
                baos.reset();
                quality -= 5;
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            }

            // If still too large, try PNG format
            if (baos.toByteArray().length > targetSizeBytes) {
                baos.reset();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);

                // If PNG is still too large, create smaller bitmap
                if (baos.toByteArray().length > targetSizeBytes) {
                    int newWidth = (int) (bitmap.getWidth() * 0.8);
                    int newHeight = (int) (bitmap.getHeight() * 0.8);
                    Bitmap smallerBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);

                    baos.reset();
                    smallerBitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos);
                    smallerBitmap.recycle();
                }
            }

            // Write to file
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(baos.toByteArray());
            fos.close();
            baos.close();

            // Log the final size
            long fileSizeKB = tempFile.length() / 1024;
            Log.d(TAG, "Compressed image size: " + fileSizeKB + " KB");

            return tempFile;

        } catch (IOException e) {
            Log.e(TAG, "Error compressing bitmap to file: " + e.getMessage());
            return null;
        }
    }

    private void uploadCompressedImageToCloudinary(File compressedFile) {
        try {
            // Create upload options
            Map<String, Object> options = new HashMap<>();
            options.put("folder", "Quizzles"); // Create Quizzles folder
            options.put("public_id", currentUserId); // Use userId as filename
            options.put("overwrite", true); // Overwrite existing image
            options.put("resource_type", "image");

            // Upload to Cloudinary
            MediaManager.get().upload(compressedFile.getAbsolutePath())
                    .options(options)
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {
                            Log.d(TAG, "Upload started");
                        }

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {
                            // You can show progress if needed
                            int progress = (int) ((bytes * 100) / totalBytes);
                            Log.d(TAG, "Upload progress: " + progress + "%");
                        }

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            isUploadingImage = false;

                            // Clean up temporary file
                            if (compressedFile.exists()) {
                                compressedFile.delete();
                            }

                            // Get the secure URL from result
                            String imageUrl = (String) resultData.get("secure_url");
                            if (imageUrl != null) {
                                // Update profile image URL in Firestore
                                updateProfileImageInFirestore(imageUrl);
                            } else {
                                Log.e(TAG, "Image URL is null in upload result");
                                showToast("Failed to get image URL");
                            }
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            isUploadingImage = false;

                            // Clean up temporary file
                            if (compressedFile.exists()) {
                                compressedFile.delete();
                            }

                            Log.e(TAG, "Cloudinary upload error: " + error.getDescription());
                            showToast("Failed to upload image. Please try again.");
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {
                            Log.d(TAG, "Upload rescheduled: " + error.getDescription());
                        }
                    })
                    .dispatch();

        } catch (Exception e) {
            isUploadingImage = false;

            // Clean up temporary file
            if (compressedFile.exists()) {
                compressedFile.delete();
            }

            Log.e(TAG, "Error uploading compressed image: " + e.getMessage());
            showToast("Error uploading image. Please try again.");
        }
    }

    private void initializeViews() {
        // Top bar
        btnBack = findViewById(R.id.btn_back);

        // Profile section
        profileImage = findViewById(R.id.profile_image);
        tvUserName = findViewById(R.id.tv_user_name);

        // Stats section
        tvlevelValue = findViewById(R.id.tv_level_value);
        tvQuizCompletedValue = findViewById(R.id.tv_quiz_completed_value);
        tvTotalPointsValue = findViewById(R.id.tv_total_points_value);

        // Menu cards
        cardPersonalInfo = findViewById(R.id.card_personal_info);
        cardQuizHistory = findViewById(R.id.card_quiz_history);
        cardFavourites = findViewById(R.id.card_favourites);
        cardSettings = findViewById(R.id.card_settings);
        cardRecommended = findViewById(R.id.card_recommended);
        cardLogout = findViewById(R.id.card_logout);
    }

    private void initializeFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            userEmail = currentUser.getEmail();
        } else {
            // User not logged in, redirect to login
            redirectToLogin();
        }
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Menu cards click listeners
        cardPersonalInfo.setOnClickListener(v -> showPersonalInfoBottomSheet());

        cardQuizHistory.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, QuizHistoryActivity.class);
            startActivity(intent);
        });

        cardFavourites.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, QuestionListActivity.class);
            intent.putExtra("from", "Favourites");
            startActivity(intent);
        });

        cardSettings.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        cardRecommended.setOnClickListener(v -> {

            Intent intent = new Intent(ProfileActivity.this, CategorysActivity.class);
            intent.putExtra("from", "Recommended");
            startActivity(intent);

        });

        // Logout card
        cardLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showPersonalInfoBottomSheet() {
        // Create BottomSheetDialog
        bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_personal_info, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Initialize bottom sheet views
        bsProfileImage = bottomSheetView.findViewById(R.id.bs_profile_image);
        CardView profile_image_container_card = bottomSheetView.findViewById(R.id.profile_image_container_card);
        TextView bsUserNameDisplay = bottomSheetView.findViewById(R.id.bs_user_name_display);
        TextInputEditText etUsername = bottomSheetView.findViewById(R.id.et_username);
        TextInputEditText etEmail = bottomSheetView.findViewById(R.id.et_email);
        TextInputEditText etCreatedAt = bottomSheetView.findViewById(R.id.et_created_at);
        MaterialButton btnCancel = bottomSheetView.findViewById(R.id.btn_cancel);
        MaterialButton btnSave = bottomSheetView.findViewById(R.id.btn_save);

        // Load current data
        loadDataIntoBottomSheet(bsProfileImage, bsUserNameDisplay, etUsername, etEmail, etCreatedAt);

        // Profile image click listener
        profile_image_container_card.setOnClickListener(v -> {
            if (isUploadingImage) {
                showToast("Please wait, image is being processed...");
                return;
            }
            checkPermissionsAndOpenGallery();
        });

        // Set click listeners
        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newUsername = etUsername.getText().toString().trim();
            if (isValidUsername(newUsername)) {
                updateUsername(newUsername);
            }
        });

        // Show bottom sheet
        bottomSheetDialog.show();
    }

    private void checkPermissionsAndOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+) - Use READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        PERMISSION_REQUEST_CODE);
            } else {
                openGallery();
            }
        } else {
            // Android 12 and below - Use READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                openGallery();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                showPermissionDialog();
            }
        }
    }

    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permission Required")
                .setMessage("This app needs storage permission to select profile image. Please grant permission in Settings.")
                .setPositiveButton("Settings", (dialog, which) -> {
                    Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openGallery() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening gallery: " + e.getMessage());
            showToast("Error opening gallery. Please try again.");
        }
    }

    private void updateProfileImageInFirestore(String imageUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("profileImageUrl", imageUrl);

        db.collection("Users")
                .document(currentUserId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Profile image URL updated successfully");
                    profileImageUrl = imageUrl;

                    // Update main profile image
                    runOnUiThread(() -> {
                        Glide.with(ProfileActivity.this)
                                .load(imageUrl)
                                .placeholder(R.drawable.profile_place_holder)
                                .error(R.drawable.profile_place_holder)
                                .into(profileImage);

                        showToast("Profile image updated successfully");
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating profile image URL", e);
                    showToast("Failed to update profile image. Please try again.");
                });
    }

    private void loadDataIntoBottomSheet(CircleImageView bsProfileImage, TextView bsUserNameDisplay,
                                         TextInputEditText etUsername, TextInputEditText etEmail,
                                         TextInputEditText etCreatedAt) {
        // Load profile image
        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(profileImageUrl)
                    .placeholder(R.drawable.profile_place_holder)
                    .error(R.drawable.profile_place_holder)
                    .into(bsProfileImage);
        }

        // Load username
        if (currentUsername != null) {
            bsUserNameDisplay.setText(currentUsername);
            etUsername.setText(currentUsername);
        }

        // Load email
        if (userEmail != null) {
            etEmail.setText(userEmail);
        }

        // Load created date - if it's already formatted, use it directly
        if (userCreatedAt != null) {
            // If userCreatedAt is already properly formatted (like "Jun 29, 2025"), use it
            // Otherwise, try to format it
            if (userCreatedAt.contains("Jan") || userCreatedAt.contains("Feb") || userCreatedAt.contains("Mar") ||
                    userCreatedAt.contains("Apr") || userCreatedAt.contains("May") || userCreatedAt.contains("Jun") ||
                    userCreatedAt.contains("Jul") || userCreatedAt.contains("Aug") || userCreatedAt.contains("Sep") ||
                    userCreatedAt.contains("Oct") || userCreatedAt.contains("Nov") || userCreatedAt.contains("Dec")) {
                etCreatedAt.setText(userCreatedAt);
            } else {
                etCreatedAt.setText(formatDate(userCreatedAt));
            }
        } else {
            etCreatedAt.setText("Unknown Date");
        }
    }

    private boolean isValidUsername(String username) {
        if (TextUtils.isEmpty(username)) {
            showToast("Username cannot be empty");
            return false;
        }

        if (username.length() < 3) {
            showToast("Username must be at least 3 characters long");
            return false;
        }

        if (username.length() > 30) {
            showToast("Username cannot exceed 30 characters");
            return false;
        }

        if (!username.matches("^[a-zA-Z0-9_ ]+$")) {
            showToast("Username can only contain letters, numbers, underscores, and spaces");
            return false;
        }

        return true;
    }

    private void updateUsername(String newUsername) {
        if (newUsername.equals(currentUsername)) {
            bottomSheetDialog.dismiss();
            return;
        }

        // Show loading state
        showToast("Updating username...");

        // Update in Firestore
        Map<String, Object> updates = new HashMap<>();
        updates.put("username", newUsername);

        db.collection("Users")
                .document(currentUserId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Username updated successfully");
                    currentUsername = newUsername;
                    tvUserName.setText(newUsername);
                    bottomSheetDialog.dismiss();
                    showToast("Username updated successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating username", e);
                    showToast("Failed to update username. Please try again.");
                });
    }

    private String formatDate(String dateString) {
        try {
            // Check if it's already in a readable format
            if (dateString.contains("Jan") || dateString.contains("Feb") || dateString.contains("Mar") ||
                    dateString.contains("Apr") || dateString.contains("May") || dateString.contains("Jun") ||
                    dateString.contains("Jul") || dateString.contains("Aug") || dateString.contains("Sep") ||
                    dateString.contains("Oct") || dateString.contains("Nov") || dateString.contains("Dec")) {
                return dateString; // Already formatted
            }

            // Try to parse as milliseconds timestamp
            long timestamp = Long.parseLong(dateString);
            Date date = new Date(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return sdf.format(date);
        } catch (NumberFormatException e) {
            // If it's not a number, try to parse other date formats
            try {
                // Try parsing ISO format (2025-06-29T...)
                if (dateString.contains("T")) {
                    SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                    Date date = isoFormat.parse(dateString);
                    SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    return displayFormat.format(date);
                }

                // Try parsing simple date format (2025-06-29)
                if (dateString.contains("-") && dateString.length() >= 10) {
                    SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date date = simpleFormat.parse(dateString.substring(0, 10));
                    SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    return displayFormat.format(date);
                }
            } catch (Exception parseException) {
                Log.e(TAG, "Error parsing date format: " + parseException.getMessage());
            }

            Log.e(TAG, "Could not parse date: " + dateString);
            return "Unknown Date";
        } catch (Exception e) {
            Log.e(TAG, "Error formatting date: " + e.getMessage());
            return "Unknown Date";
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void loadUserData() {
        if (currentUserId == null) {
            Log.e(TAG, "User ID is null");
            return;
        }

        // First, get user basic info from Users collection
        db.collection("Users")
                .document(currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            // Load basic user info
                            loadBasicUserInfo(document);
                            // Then load user stats
                            loadUserStats();
                        } else {
                            Log.d(TAG, "No such document for user basic info");
                            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.d(TAG, "Get user basic info failed with ", task.getException());
                        Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadBasicUserInfo(DocumentSnapshot document) {
        try {
            // Load username
            currentUsername = document.getString("username");
            if (currentUsername != null && !currentUsername.isEmpty()) {
                tvUserName.setText(currentUsername);
            }

            // Load profile image URL
            profileImageUrl = document.getString("profileImageUrl");
            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                Glide.with(this)
                        .load(profileImageUrl)
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .into(profileImage);
            }

            // Load created date - handle different possible field names and formats
            if (document.contains("createdAt")) {
                Object createdAtObj = document.get("createdAt");
                if (createdAtObj != null) {
                    if (createdAtObj instanceof com.google.firebase.Timestamp) {
                        // If it's a Firebase Timestamp
                        com.google.firebase.Timestamp timestamp = (com.google.firebase.Timestamp) createdAtObj;
                        Date date = timestamp.toDate();
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        userCreatedAt = sdf.format(date);
                    } else if (createdAtObj instanceof Date) {
                        // If it's a Date object
                        Date date = (Date) createdAtObj;
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        userCreatedAt = sdf.format(date);
                    } else {
                        // If it's a string or other format
                        userCreatedAt = createdAtObj.toString();
                    }
                }
            } else if (document.contains("registrationDate")) {
                // Alternative field name
                Object createdAtObj = document.get("registrationDate");
                if (createdAtObj != null) {
                    if (createdAtObj instanceof com.google.firebase.Timestamp) {
                        com.google.firebase.Timestamp timestamp = (com.google.firebase.Timestamp) createdAtObj;
                        Date date = timestamp.toDate();
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        userCreatedAt = sdf.format(date);
                    } else {
                        userCreatedAt = createdAtObj.toString();
                    }
                }
            } else if (document.contains("timestamp")) {
                // Another alternative field name
                Object timestampObj = document.get("timestamp");
                if (timestampObj != null) {
                    if (timestampObj instanceof com.google.firebase.Timestamp) {
                        com.google.firebase.Timestamp timestamp = (com.google.firebase.Timestamp) timestampObj;
                        Date date = timestamp.toDate();
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        userCreatedAt = sdf.format(date);
                    } else {
                        userCreatedAt = timestampObj.toString();
                    }
                }
            }

            Log.d(TAG, "Basic user info loaded successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error loading basic user info: " + e.getMessage());
        }
    }

    private void loadUserStats() {
        // Load user stats from LeaderBoardDetails/userStats
        db.collection("Users")
                .document(currentUserId)
                .collection("LeaderBoardDetails")
                .document("userStats")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            loadUserStatsData(document);
                        } else {
                            Log.d(TAG, "No userStats document found");
                            // Set default values
                            setDefaultStats();
                        }
                    } else {
                        Log.d(TAG, "Get userStats failed with ", task.getException());
                        Toast.makeText(this, "Failed to load user statistics", Toast.LENGTH_SHORT).show();
                        setDefaultStats();
                    }
                });
    }

    private void loadUserStatsData(DocumentSnapshot document) {
        try {
            // Load ranking
            String level = document.getString("Level");
            if (level != null) {
                tvlevelValue.setText(level);
            }

            // Load total correct answers
            Long totalQuizCompletedValue = document.getLong("TotalNumberOfPlayingQuiz");
            if (totalQuizCompletedValue != null) {
                tvQuizCompletedValue.setText(String.valueOf(totalQuizCompletedValue));
            } else {
                // Try alternative field name
                totalQuizCompletedValue = document.getLong("TotalNumberOfPlayingQuiz");
                if (totalQuizCompletedValue != null) {
                    tvQuizCompletedValue.setText(String.valueOf(totalQuizCompletedValue));
                }
            }

            // Load total points
            Long totalPoints = document.getLong("totalPoints");
            if (totalPoints != null) {
                tvTotalPointsValue.setText(String.valueOf(totalPoints));
            }

            Log.d(TAG, "User stats loaded successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error loading user stats: " + e.getMessage());
            setDefaultStats();
        }
    }

    private void setDefaultStats() {
        tvlevelValue.setText("Novice");
        tvQuizCompletedValue.setText("0");
        tvTotalPointsValue.setText("0");
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void performLogout() {
        try {
            // Sign out from Firebase Auth
            mAuth.signOut();

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Redirect to login activity
            redirectToLogin();

        } catch (Exception e) {
            Log.e(TAG, "Error during logout: " + e.getMessage());
            Toast.makeText(this, "Logout failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, SigninActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data when returning to this activity
        if (currentUserId != null) {
            loadUserData();
        }
    }
}