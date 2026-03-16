package com.example.trackifytheexpensemanager.data.model;

import androidx.room.Embedded;

/**
 * CategoryBudgetStatus - POJO for budget tracking
 * 
 * Combines Category info with spending data
 * Used to display budget progress cards
 * 
 * @author Trackify Team
 */
public class CategoryBudgetStatus {

    @Embedded
    private Category category;

    private double totalSpent;

    public CategoryBudgetStatus() {
    }

    // Getters and Setters
    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    /**
     * Calculate budget usage percentage
     */
    public double getUsagePercentage() {
        if (category == null || category.getBudgetLimit() <= 0) {
            return 0;
        }
        return (totalSpent / category.getBudgetLimit()) * 100;
    }

    /**
     * Get remaining budget
     */
    public double getRemainingBudget() {
        if (category == null) {
            return 0;
        }
        return category.getBudgetLimit() - totalSpent;
    }

    /**
     * Check if budget is exceeded
     */
    public boolean isOverBudget() {
        return getUsagePercentage() > 100;
    }

    /**
     * Check if budget is in warning zone (>80%)
     */
    public boolean isWarningZone() {
        double percentage = getUsagePercentage();
        return percentage > 80 && percentage <= 100;
    }

    /**
     * Check if budget is safe (<80%)
     */
    public boolean isSafeZone() {
        return getUsagePercentage() <= 80;
    }
}
