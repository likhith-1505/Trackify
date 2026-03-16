package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.databinding.ItemSavingsCategoryBinding;
import com.example.trackifytheexpensemanager.utils.SavingsHelper;

/**
 * SavingsCategoryAdapter - Grid adapter for goal category selection
 */
public class SavingsCategoryAdapter extends RecyclerView.Adapter<SavingsCategoryAdapter.CategoryViewHolder> {

    private final String[] categories;
    private int selectedPosition = -1;
    private OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(String category);
    }

    public SavingsCategoryAdapter() {
        this.categories = SavingsHelper.getCategories();
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }
    
    /**
     * Pre-select a category (for edit mode)
     */
    public void setSelectedCategory(String category) {
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                selectedPosition = i;
                notifyItemChanged(i);
                break;
            }
        }
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSavingsCategoryBinding binding = ItemSavingsCategoryBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories[position], position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return categories.length;
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemSavingsCategoryBinding binding;

        public CategoryViewHolder(@NonNull ItemSavingsCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String category, boolean isSelected) {
            // Set category name
            String displayName = SavingsHelper.getCategoryDisplayName(category);
            binding.tvCategoryName.setText(displayName);

            // Set icon
            int iconRes = SavingsHelper.getIconForCategory(category);
            binding.ivCategoryIcon.setImageResource(iconRes);

            // Set selection state
            if (isSelected) {
                binding.categoryCard.setStrokeWidth(4);
                binding.categoryCard.setCardElevation(8f);
                try {
                    String color = SavingsHelper.getColorForCategory(category);
                    binding.categoryCard.setStrokeColor(Color.parseColor(color));
                    binding.ivCategoryIcon.setColorFilter(Color.parseColor(color));
                } catch (Exception e) {
                    binding.categoryCard.setStrokeColor(Color.parseColor("#F2C94C"));
                    binding.ivCategoryIcon.setColorFilter(Color.parseColor("#F2C94C"));
                }
            } else {
                binding.categoryCard.setStrokeWidth(0);
                binding.categoryCard.setCardElevation(4f);
                binding.ivCategoryIcon.setColorFilter(Color.parseColor("#F2C94C"));
            }

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                
                int previousSelected = selectedPosition;
                selectedPosition = getAdapterPosition();
                
                // Notify changes
                if (previousSelected != -1) {
                    notifyItemChanged(previousSelected);
                }
                notifyItemChanged(selectedPosition);
                
                // Callback
                if (listener != null) {
                    listener.onCategorySelected(category);
                }
            });
        }
    }
}
