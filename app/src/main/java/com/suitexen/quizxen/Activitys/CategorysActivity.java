package com.suitexen.quizxen.Activitys;

import static android.content.ContentValues.TAG;
import static java.security.AccessController.getContext;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.suitexen.quizxen.Adapters.CategoryAdapter;
import com.suitexen.quizxen.Models.CategoryModel;
import com.suitexen.quizxen.R;

import java.util.List;

public class CategorysActivity extends AppCompatActivity {

    ImageView backButton;
    RecyclerView recyclerView;
    TextView title;

    // Firebase
    private FirebaseFirestore db;

    // RecyclerView related
    private CategoryAdapter adapter;
    private List<CategoryModel> categories;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_categorys);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        progressBar = findViewById(R.id.progressBar);


        backButton = findViewById(R.id.backButton);
        recyclerView = findViewById(R.id.categorysRecyclearview);
        title = findViewById(R.id.title);

        progressBar.setVisibility(View.VISIBLE);

        String from = getIntent().getStringExtra("from");

        if (from != null && from.equals("Recommended")) {
            title.setText("Recommended");
        }

        backButton.setOnClickListener(v -> {
            onBackPressed();
        });


        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize RecyclerView
        categories = new java.util.ArrayList<>();
        setupRecyclerView();

        // Fetch categories from Firestore
        fetchCategoriesFromFirestore();






    }//-----------


    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(CategorysActivity.this, 3));
        adapter = new CategoryAdapter(categories);
        recyclerView.setAdapter(adapter);
    }

    private void fetchCategoriesFromFirestore() {
        Log.d(TAG, "Fetching categories from Firestore...");

        db.collection("Categorys")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            categories.clear(); // Clear existing data


                            for (QueryDocumentSnapshot document : task.getResult()) {


                                try {
                                    // Get data from Firestore document
                                    String categoryName = document.getString("categoryName");
                                    String totalQuestions = document.getString("totalQuestions");
                                    String imgUrl = document.getString("imgUrl");

                                    // Validate data
                                    if (categoryName == null || categoryName.isEmpty()) {
                                        categoryName = "Unknown Category";
                                    }
                                    if (totalQuestions == null || totalQuestions.isEmpty()) {
                                        totalQuestions = "0";
                                    }

                                    // Create CategoryModel object with image URL
                                    CategoryModel category = new CategoryModel(
                                            categoryName,
                                            totalQuestions,
                                            imgUrl != null ? imgUrl : "" // Pass URL directly
                                    );

                                    categories.add(category);


                                    Log.d(TAG, "Category loaded: " + categoryName + " with " + totalQuestions + " questions");

                                } catch (Exception e) {
                                    Log.e(TAG, "Error parsing document: " + document.getId(), e);
                                }
                            }

                            // Notify adapter that data has changed
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }

                            Log.d(TAG, "Total categories loaded: " + categories.size());

                            if (categories.isEmpty()) {
                                Log.w(TAG, "No categories found in Firestore");
                                // Optionally show a message to user
                                if (getContext() != null) {
                                    Toast.makeText(CategorysActivity.this, "No categories available", Toast.LENGTH_SHORT).show();
                                }
                            }

                            progressBar.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);

                        } else {
                            Log.e(TAG, "Error getting categories: ", task.getException());

                            // Show error message to user
                            if (getContext() != null) {
                                Toast.makeText(CategorysActivity.this, "Failed to load categories", Toast.LENGTH_SHORT).show();
                            }

                            // Load fallback categories if needed

                        }
                    }
                });
    }
}