package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.CategoryBudgetStatus;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * BudgetAdapter - RecyclerView adapter for budget cards
 * 
 * Displays category budgets with progress indicators
 * Color-coded based on spending level:
 * - Green (<80%): Safe zone
 * - Yellow (80-100%): Warning zone
 * - Red (>100%): Over budget
 * 
 * @author Trackify Team
 */
public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<CategoryBudgetStatus> budgetList = new ArrayList<>();

    public void setBudgetList(List<CategoryBudgetStatus> budgetList) {
        this.budgetList = budgetList != null ? budgetList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        CategoryBudgetStatus status = budgetList.get(position);
        holder.bind(status);
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    static class BudgetViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvCategoryIcon;
        private final TextView tvCategoryName;
        private final TextView tvSpentAmount;
        private final TextView tvBudgetLimit;
        private final LinearProgressIndicator progressBudget;
        private final TextView tvBudgetStatus;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryIcon = itemView.findViewById(R.id.tv_category_icon);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvSpentAmount = itemView.findViewById(R.id.tv_spent_amount);
            tvBudgetLimit = itemView.findViewById(R.id.tv_budget_limit);
            progressBudget = itemView.findViewById(R.id.progress_budget);
            tvBudgetStatus = itemView.findViewById(R.id.tv_budget_status);
        }

        public void bind(CategoryBudgetStatus status) {
            // Category info
            tvCategoryIcon.setText(status.getCategory().getIconName());
            tvCategoryName.setText(status.getCategory().getName());

            // Amounts
            tvSpentAmount.setText(String.format(Locale.getDefault(), "₹%.0f", status.getTotalSpent()));
            tvBudgetLimit.setText(String.format(Locale.getDefault(), "₹%.0f", status.getCategory().getBudgetLimit()));

            // Progress
            int progress = (int) Math.min(status.getUsagePercentage(), 100);
            progressBudget.setProgress(progress);

            // Determine color based on usage
            int color;
            String statusText;

            if (status.isOverBudget()) {
                // Red - Over budget
                color = Color.parseColor("#FF5252"); // fluorescent_red
                double overspent = Math.abs(status.getRemainingBudget());
                statusText = String.format(Locale.getDefault(), "₹%.0f over budget!", overspent);
            } else if (status.isWarningZone()) {
                // Yellow - Warning zone (80-100%)
                color = Color.parseColor("#F2C94C"); // matte_gold
                statusText = String.format(Locale.getDefault(), "₹%.0f remaining", status.getRemainingBudget());
            } else {
                // Green - Safe zone (<80%)
                color = Color.parseColor("#00E676"); // neon_mint
                statusText = String.format(Locale.getDefault(), "₹%.0f remaining", status.getRemainingBudget());
            }

            progressBudget.setIndicatorColor(color);
            tvBudgetStatus.setText(statusText);
            tvBudgetStatus.setTextColor(color);
        }
    }
}
