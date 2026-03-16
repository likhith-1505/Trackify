package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.example.trackifytheexpensemanager.data.model.DashboardStats;

/**
 * DashboardDao - Specialized queries for dashboard lightning-fast loading
 * 
 * Optimized aggregate queries for:
 * - Monthly income/expense totals
 * - Category-wise breakdown
 * - Quick stats
 * 
 * @author Trackify Team
 */
@Dao
public interface DashboardDao {

    /**
     * Get total expense for current month
     * Lightning-fast query with indexed date column
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Expense' AND date >= :startOfMonth")
    LiveData<Double> getTotalExpenseForMonth(long startOfMonth);

    /**
     * Get total income for current month
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Income' AND date >= :startOfMonth")
    LiveData<Double> getTotalIncomeForMonth(long startOfMonth);

    /**
     * Get total expense for today
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Expense' AND date >= :startOfDay AND date <= :endOfDay")
    LiveData<Double> getTotalExpenseForToday(long startOfDay, long endOfDay);

    /**
     * Get total income for today
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Income' AND date >= :startOfDay AND date <= :endOfDay")
    LiveData<Double> getTotalIncomeForToday(long startOfDay, long endOfDay);

    /**
     * Get expense breakdown by category for current month
     */
    @Query("SELECT c.name as categoryName, c.color as categoryColor, c.icon_name as categoryIcon, " +
           "SUM(t.amount) as total, COUNT(t.id) as count " +
           "FROM transactions t " +
           "INNER JOIN categories c ON t.category_id = c.id " +
           "WHERE t.type = 'Expense' AND t.date >= :startOfMonth " +
           "GROUP BY t.category_id " +
           "ORDER BY total DESC")
    LiveData<java.util.List<CategoryExpense>> getCategoryExpenseBreakdown(long startOfMonth);

    /**
     * Get top spending categories (top 5)
     */
    @Query("SELECT c.name as categoryName, c.color as categoryColor, c.icon_name as categoryIcon, " +
           "SUM(t.amount) as total, COUNT(t.id) as count " +
           "FROM transactions t " +
           "INNER JOIN categories c ON t.category_id = c.id " +
           "WHERE t.type = 'Expense' AND t.date >= :startOfMonth " +
           "GROUP BY t.category_id " +
           "ORDER BY total DESC " +
           "LIMIT 5")
    LiveData<java.util.List<CategoryExpense>> getTopSpendingCategories(long startOfMonth);

    /**
     * Get transaction count for period
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE date >= :startDate AND date <= :endDate")
    LiveData<Integer> getTransactionCountForPeriod(long startDate, long endDate);

    /**
     * Get average expense per day for current month
     */
    @Query("SELECT AVG(daily_total) FROM (" +
           "SELECT SUM(amount) as daily_total " +
           "FROM transactions " +
           "WHERE type = 'Expense' AND date >= :startOfMonth " +
           "GROUP BY date(date/1000, 'unixepoch'))")
    LiveData<Double> getAverageExpensePerDay(long startOfMonth);

    /**
     * POJO for category expense breakdown
     */
    class CategoryExpense {
        public String categoryName;
        public String categoryColor;
        public String categoryIcon;
        public double total;
        public int count;
    }
}
