package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.databinding.ItemCategoryBinding;
import com.example.trackifytheexpensemanager.utils.CategoryIconHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * CategoryAdapter - List adapter for category management with DiffUtil
 */
public class CategoryAdapter extends ListAdapter<Category, CategoryAdapter.ViewHolder> {

    private OnCategoryActionListener editListener;
    private OnCategoryActionListener deleteListener;

    private static final DiffUtil.ItemCallback<Category> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<Category>() {
            @Override
            public boolean areItemsTheSame(@NonNull Category oldItem, @NonNull Category newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull Category oldItem, @NonNull Category newItem) {
                return oldItem.getName().equals(newItem.getName()) &&
                       oldItem.getType().equals(newItem.getType()) &&
                       oldItem.getBudgetLimit() == newItem.getBudgetLimit();
            }
        };

    public interface OnCategoryActionListener {
        void onAction(Category category);
    }

    public CategoryAdapter(OnCategoryActionListener editListener, OnCategoryActionListener deleteListener) {
        super(DIFF_CALLBACK);
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        ViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Category category) {
            binding.tvName.setText(category.getName());
            binding.tvType.setText(category.getType());
            
            // Set icon using CategoryIconHelper
            int iconRes = CategoryIconHelper.getIconResource(category.getName());
            binding.tvIcon.setImageResource(iconRes);
            
            // Set icon tint based on category type
            int tintColor = CategoryIconHelper.getIconTint(category.getType());
            binding.tvIcon.setColorFilter(ContextCompat.getColor(itemView.getContext(), tintColor));
            
            // Display budget info if set
            if (category.hasBudget()) {
                binding.tvBudget.setText(String.format("Budget: ₹%.0f/month", category.getBudgetLimit()));
                binding.tvBudget.setVisibility(android.view.View.VISIBLE);
            } else {
                binding.tvBudget.setVisibility(android.view.View.GONE);
            }

            // Set type color
            if ("Income".equals(category.getType())) {
                binding.tvType.setTextColor(Color.parseColor("#00E676"));
            } else {
                binding.tvType.setTextColor(Color.parseColor("#FF5252"));
            }

            // Edit on item click
            itemView.setOnClickListener(v -> {
                if (editListener != null) {
                    editListener.onAction(category);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    // Show confirmation dialog
                    new MaterialAlertDialogBuilder(itemView.getContext())
                        .setTitle("Delete Category?")
                        .setMessage("Delete \"" + category.getName() + "\"? All associated transactions will become uncategorized.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            deleteListener.onAction(category);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                }
            });
        }
    }
}
