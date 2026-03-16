package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.databinding.ItemCategoryChipBinding;
import com.example.trackifytheexpensemanager.utils.CategoryIconHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * CategoryChipAdapter - Grid adapter for category selection
 */
public class CategoryChipAdapter extends RecyclerView.Adapter<CategoryChipAdapter.ViewHolder> {

    private List<Category> categories = new ArrayList<>();
    private int selectedPosition = -1;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category, int position);
    }

    public CategoryChipAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        if (oldPosition != -1) {
            notifyItemChanged(oldPosition);
        }
        if (selectedPosition != -1) {
            notifyItemChanged(selectedPosition);
        }
    }

    public Category getSelectedCategory() {
        if (selectedPosition >= 0 && selectedPosition < categories.size()) {
            return categories.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryChipBinding binding = ItemCategoryChipBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(categories.get(position), position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryChipBinding binding;

        ViewHolder(ItemCategoryChipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    setSelectedPosition(position);
                    listener.onCategoryClick(categories.get(position), position);
                }
            });
        }

        void bind(Category category, boolean isSelected) {
            binding.tvName.setText(category.getName());
            
            // Set icon using CategoryIconHelper
            int iconRes = CategoryIconHelper.getIconResource(category.getName());
            binding.tvIcon.setImageResource(iconRes);

            // Highlight selected category
            if (isSelected) {
                binding.cardCategory.setCardBackgroundColor(Color.parseColor(category.getColor()));
                binding.tvIcon.setColorFilter(Color.WHITE);
            } else {
                binding.cardCategory.setCardBackgroundColor(Color.parseColor("#1F2933"));
                try {
                    binding.tvIcon.setColorFilter(Color.parseColor(category.getColor()));
                } catch (Exception e) {
                    binding.tvIcon.setColorFilter(Color.parseColor("#F2C94C"));
                }
            }
        }
    }
}
