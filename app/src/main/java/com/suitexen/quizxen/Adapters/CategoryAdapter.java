package com.suitexen.quizxen.Adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.suitexen.quizxen.Activitys.AutomationActivity;
import com.suitexen.quizxen.Models.CategoryModel;
import com.suitexen.quizxen.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private List<CategoryModel> categoryList;

    public CategoryAdapter(List<CategoryModel> categoryList) {
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public CategoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.category_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.ViewHolder holder, int position) {
        CategoryModel category = categoryList.get(position);

        // Set category title/name
        holder.tvTitle.setText(category.getCategoryName());

        // Set question count
        holder.tvQuestionCount.setText(category.getTotalQuestions() + " questions");

        // Handle image loading - both URL and local drawable support
        String imageUrl = category.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Load image from URL using Glide
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .into(holder.ivIcon);
        }

        // Handle item click
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get category details
                String categoryName = category.getCategoryName();
                String questionCount = category.getTotalQuestions();

                // Start AutomationActivity with category details
                Intent intent = new Intent(v.getContext(), AutomationActivity.class);
                intent.putExtra("categoryName", categoryName);
                intent.putExtra("questionCount", questionCount);
                intent.putExtra("imageUrl", category.getImageUrl()); // Pass image URL as well
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList != null ? categoryList.size() : 0;
    }



    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvQuestionCount;
        ImageView ivIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCategoryName);
            ivIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvQuestionCount = itemView.findViewById(R.id.tvQuestionCount);
        }
    }
}