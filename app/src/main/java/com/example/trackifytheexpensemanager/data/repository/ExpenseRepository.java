package com.example.trackifytheexpensemanager.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.trackifytheexpensemanager.data.dao.CategoryDao;
import com.example.trackifytheexpensemanager.data.dao.DashboardDao;
import com.example.trackifytheexpensemanager.data.dao.RecurringRuleDao;
import com.example.trackifytheexpensemanager.data.dao.TransactionDao;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.data.model.CategoryBudgetStatus;
import com.example.trackifytheexpensemanager.data.model.RecurringRule;
import com.example.trackifytheexpensemanager.data.model.Transaction;
import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ExpenseRepository - Single source of truth for data operations
 * 
 * Features:
 * - ExecutorService for background thread management (Java)
 * - Clean API for ViewModels
 * - Centralized data access
 * 
 * @author Trackify Team
 */
public class ExpenseRepository {

    private final CategoryDao categoryDao;
    private final TransactionDao transactionDao;
    private final RecurringRuleDao recurringRuleDao;
    private final DashboardDao dashboardDao;

    private final ExecutorService executorService;

    /**
     * Constructor
     */
    public ExpenseRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        categoryDao = database.categoryDao();
        transactionDao = database.transactionDao();
        recurringRuleDao = database.recurringRuleDao();
        dashboardDao = database.dashboardDao();

        // Create thread pool for background operations
        executorService = Executors.newFixedThreadPool(4);
    }

    // ==================== CATEGORY OPERATIONS ====================

    public void insertCategory(Category category, OnInsertListener listener) {
        executorService.execute(() -> {
            long id = categoryDao.insert(category);
            if (listener != null) {
                listener.onInserted(id);
            }
        });
    }

    public void updateCategory(Category category) {
        executorService.execute(() -> categoryDao.update(category));
    }

    public void deleteCategory(Category category) {
        executorService.execute(() -> categoryDao.delete(category));
    }

    public LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public LiveData<List<Category>> getMainCategories() {
        return categoryDao.getMainCategories();
    }

    public LiveData<List<Category>> getSubcategories(int parentId) {
        return categoryDao.getSubcategories(parentId);
    }

    public LiveData<List<Category>> getCategoriesByType(String type) {
        return categoryDao.getCategoriesByType(type);
    }

    public LiveData<List<Category>> getMainCategoriesByType(String type) {
        return categoryDao.getMainCategoriesByType(type);
    }

    public LiveData<Category> getCategoryById(int categoryId) {
        return categoryDao.getCategoryById(categoryId);
    }

    public LiveData<List<CategoryBudgetStatus>> getCategoriesWithBudget() {
        return categoryDao.getCategoriesWithBudget();
    }

    // ==================== TRANSACTION OPERATIONS ====================

    public void insertTransaction(Transaction transaction, OnInsertListener listener) {
        executorService.execute(() -> {
            long id = transactionDao.insert(transaction);
            if (listener != null) {
                listener.onInserted(id);
            }
        });
    }

    public void updateTransaction(Transaction transaction) {
        executorService.execute(() -> transactionDao.update(transaction));
    }

    public void deleteTransaction(Transaction transaction) {
        executorService.execute(() -> transactionDao.delete(transaction));
    }

    public LiveData<List<TransactionWithCategory>> getTransactionsWithCategory() {
        return transactionDao.getTransactionsWithCategory();
    }

    public LiveData<List<TransactionWithCategory>> getTransactionsByDateRange(long startDate, long endDate) {
        return transactionDao.getTransactionsByDateRange(startDate, endDate);
    }

    public LiveData<List<TransactionWithCategory>> getTransactionsByType(String type) {
        return transactionDao.getTransactionsByType(type);
    }

    public LiveData<List<TransactionWithCategory>> getTransactionsByCategory(int categoryId) {
        return transactionDao.getTransactionsByCategory(categoryId);
    }

    public LiveData<List<TransactionWithCategory>> getRecentTransactions(int limit) {
        return transactionDao.getRecentTransactions(limit);
    }

    public LiveData<List<TransactionWithCategory>> searchTransactions(String searchQuery) {
        return transactionDao.searchTransactions(searchQuery);
    }

    public LiveData<Double> getTotalByTypeAndDateRange(String type, long startDate, long endDate) {
        return transactionDao.getTotalByTypeAndDateRange(type, startDate, endDate);
    }

    // ==================== RECURRING RULE OPERATIONS ====================

    public void insertRecurringRule(RecurringRule rule, OnInsertListener listener) {
        executorService.execute(() -> {
            long id = recurringRuleDao.insert(rule);
            if (listener != null) {
                listener.onInserted(id);
            }
        });
    }

    public void updateRecurringRule(RecurringRule rule) {
        executorService.execute(() -> recurringRuleDao.update(rule));
    }

    public void deleteRecurringRule(RecurringRule rule) {
        executorService.execute(() -> recurringRuleDao.delete(rule));
    }

    public LiveData<List<RecurringRule>> getAllRecurringRules() {
        return recurringRuleDao.getAllRecurringRules();
    }

    public LiveData<List<RecurringRule>> getActiveRecurringRules() {
        return recurringRuleDao.getActiveRecurringRules();
    }

    public LiveData<RecurringRule> getRecurringRuleById(int ruleId) {
        return recurringRuleDao.getRecurringRuleById(ruleId);
    }

    // ==================== DASHBOARD OPERATIONS ====================

    public LiveData<Double> getTotalExpenseForMonth(long startOfMonth) {
        return dashboardDao.getTotalExpenseForMonth(startOfMonth);
    }

    public LiveData<Double> getTotalIncomeForMonth(long startOfMonth) {
        return dashboardDao.getTotalIncomeForMonth(startOfMonth);
    }

    public LiveData<Double> getTotalExpenseForToday(long startOfDay, long endOfDay) {
        return dashboardDao.getTotalExpenseForToday(startOfDay, endOfDay);
    }

    public LiveData<Double> getTotalIncomeForToday(long startOfDay, long endOfDay) {
        return dashboardDao.getTotalIncomeForToday(startOfDay, endOfDay);
    }

    public LiveData<List<DashboardDao.CategoryExpense>> getCategoryExpenseBreakdown(long startOfMonth) {
        return dashboardDao.getCategoryExpenseBreakdown(startOfMonth);
    }

    public LiveData<List<DashboardDao.CategoryExpense>> getTopSpendingCategories(long startOfMonth) {
        return dashboardDao.getTopSpendingCategories(startOfMonth);
    }

    public LiveData<Integer> getTransactionCountForPeriod(long startDate, long endDate) {
        return dashboardDao.getTransactionCountForPeriod(startDate, endDate);
    }

    public LiveData<Double> getAverageExpensePerDay(long startOfMonth) {
        return dashboardDao.getAverageExpensePerDay(startOfMonth);
    }

    // ==================== UPDATE & DELETE ====================

    /**
     * Update existing transaction
     */
    public void updateTransaction(Transaction transaction, OnUpdateListener listener) {
        executorService.execute(() -> {
            try {
                transactionDao.update(transaction);
                if (listener != null) {
                    listener.onUpdated(true);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onUpdated(false);
                }
            }
        });
    }

    /**
     * Delete transaction by ID
     */
    public void deleteTransaction(int transactionId, OnDeleteListener listener) {
        executorService.execute(() -> {
            try {
                transactionDao.deleteById(transactionId);
                if (listener != null) {
                    listener.onDeleted(true);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onDeleted(false);
                }
            }
        });
    }

    // ==================== UTILITY ====================

    /**
     * Shutdown executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }

    /**
     * Callback interface for insert operations
     */
    public interface OnInsertListener {
        void onInserted(long id);
    }

    /**
     * Callback interface for update operations
     */
    public interface OnUpdateListener {
        void onUpdated(boolean success);
    }

    /**
     * Callback interface for delete operations
     */
    public interface OnDeleteListener {
        void onDeleted(boolean success);
    }
}
