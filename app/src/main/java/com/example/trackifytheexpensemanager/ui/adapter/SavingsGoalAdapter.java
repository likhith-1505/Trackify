package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.ItemSavingGoalBinding;
import com.example.trackifytheexpensemanager.utils.CategoryIconHelper;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;

/**
 * SavingsGoalAdapter - RecyclerView Adapter for Saving Goals
 * 
 * Features:
 * - ListAdapter with DiffUtil for efficient updates
 * - Circular and linear progress indicators
 * - Colored icon containers
 * - Add money button callback
 * - Haptic feedback on interactions
 * 
 * @author Trackify Team
 */
public class SavingsGoalAdapter extends ListAdapter<SavingGoal, SavingsGoalAdapter.GoalViewHolder> {

    private OnGoalClickListener listener;

    public interface OnGoalClickListener {
        void onAddMoneyClick(SavingGoal goal);
        void onGoalClick(SavingGoal goal);
    }

    public SavingsGoalAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<SavingGoal> DIFF_CALLBACK = new DiffUtil.ItemCallback<SavingGoal>() {
        @Override
        public boolean areItemsTheSame(@NonNull SavingGoal oldItem, @NonNull SavingGoal newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull SavingGoal oldItem, @NonNull SavingGoal newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getSavedAmount() == newItem.getSavedAmount() &&
                   oldItem.getTargetAmount() == newItem.getTargetAmount() &&
                   oldItem.getColor().equals(newItem.getColor()) &&
                   oldItem.getIcon().equals(newItem.getIcon());
        }
    };

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSavingGoalBinding binding = ItemSavingGoalBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new GoalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        SavingGoal goal = getItem(position);
        holder.bind(goal);
    }

    public void setOnGoalClickListener(OnGoalClickListener listener) {
        this.listener = listener;
    }

    class GoalViewHolder extends RecyclerView.ViewHolder {
        private final ItemSavingGoalBinding binding;

        public GoalViewHolder(@NonNull ItemSavingGoalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SavingGoal goal) {
            // Set goal name
            binding.tvGoalName.setText(goal.getName());

            // Set icon
            int iconRes = CategoryIconHelper.getIconResource(goal.getIcon());
            binding.ivGoalIcon.setImageResource(iconRes);

            // Set icon background color
            try {
                int color = Color.parseColor(goal.getColor());
                GradientDrawable background = new GradientDrawable();
                background.setShape(GradientDrawable.OVAL);
                background.setColor(color);
                binding.iconContainer.setCardBackgroundColor(color);
            } catch (Exception e) {
                binding.iconContainer.setCardBackgroundColor(Color.parseColor("#F2C94C"));
            }

            // Set amounts
            String savedText = CurrencyUtils.formatWithoutDecimals(goal.getSavedAmount());
            String targetText = CurrencyUtils.formatWithoutDecimals(goal.getTargetAmount());
            binding.tvAmountInfo.setText(savedText + " / " + targetText);

            // Set remaining amount
            String remainingText = CurrencyUtils.formatWithoutDecimals(goal.getRemainingAmount()) + " remaining";
            binding.tvRemaining.setText(remainingText);

            // Set progress
            int progress = goal.getProgressPercentage();
            binding.progressBar.setProgress(progress);
            binding.progressCircle.setProgress(progress);
            binding.tvProgressPercentage.setText(progress + "%");

            // Change colors if completed
            if (goal.isCompleted()) {
                binding.tvRemaining.setText("🏆 Goal Achieved! 🎉");
                binding.tvRemaining.setTextColor(itemView.getContext().getColor(R.color.success));
                binding.btnAddMoney.setEnabled(false);
                binding.btnAddMoney.setAlpha(0.5f);
                binding.btnAddMoney.setText("Completed");
                
                // Change progress colors to gold
                binding.progressBar.setProgressTintList(
                    itemView.getContext().getColorStateList(R.color.matte_gold));
                binding.progressCircle.setIndicatorColor(
                    itemView.getContext().getColor(R.color.matte_gold));
            } else {
                binding.tvRemaining.setTextColor(itemView.getContext().getColor(R.color.text_secondary));
                binding.btnAddMoney.setEnabled(true);
                binding.btnAddMoney.setAlpha(1.0f);
                binding.btnAddMoney.setText("Add Money");
            }

            // Add Money button click
            binding.btnAddMoney.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (listener != null) {
                    listener.onAddMoneyClick(goal);
                }
            });

            // Card click
            binding.getRoot().setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (listener != null) {
                    listener.onGoalClick(goal);
                }
            });
        }
    }
}
