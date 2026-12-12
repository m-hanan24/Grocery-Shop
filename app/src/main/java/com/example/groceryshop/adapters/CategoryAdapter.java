package com.example.groceryshop.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.models.Category;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategorySelected(Category category);
    }

    private final Context context;
    private final List<Category> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;
    private String selectedCategoryName = "All";

    public CategoryAdapter(Context context, List<Category> initialCategories,
                           String initialSelected, OnCategoryClickListener listener) {
        this.context = context;
        this.listener = listener;
        if (initialSelected != null) {
            this.selectedCategoryName = initialSelected;
        }
        if (initialCategories != null) {
            this.categories.addAll(initialCategories);
        }
    }

    public void setSelectedCategoryName(String categoryName) {
        this.selectedCategoryName = categoryName;
        notifyDataSetChanged();
    }

    public void updateCategories(List<Category> newCategories) {
        categories.clear();
        if (newCategories != null) {
            categories.addAll(newCategories);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.bind(category, category.getName().equalsIgnoreCase(selectedCategoryName));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final ImageView ivIcon;
        private final TextView tvName;
        private final TextView tvCount;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_category);
            ivIcon = itemView.findViewById(R.id.iv_category_icon);
            tvName = itemView.findViewById(R.id.tv_category_name);
            tvCount = itemView.findViewById(R.id.tv_category_count);
        }

        void bind(Category category, boolean isSelected) {
            ivIcon.setImageResource(category.getIconResId());
            tvName.setText(category.getName());
            tvCount.setText(category.getProductCount() + " items");

            if (isSelected) {
                card.setStrokeWidth(4);
                card.setStrokeColor(ContextCompat.getColor(context, R.color.green_primary));
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.green_soft));
            } else {
                card.setStrokeWidth(1);
                card.setStrokeColor(ContextCompat.getColor(context, R.color.divider_color));
                card.setCardBackgroundColor(ContextCompat.getColor(context, R.color.bg_surface));
            }

            itemView.setOnClickListener(v -> {
                selectedCategoryName = category.getName();
                notifyDataSetChanged();
                listener.onCategorySelected(category);
            });
        }
    }
}
