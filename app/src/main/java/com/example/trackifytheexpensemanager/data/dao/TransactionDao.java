package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;

import java.util.List;

/**
 * TransactionDao - Data Access Object for Transaction operations
 * 
 * Features:
 * - @Relation queries to fetch transactions with category data
 * - Date-range filtering
 * - Type-based queries
 * 
 * @author Trackify Team
 */
@Dao
public interface TransactionDao {

    @Insert
    long insert(com.example.trackifytheexpensemanager.data.model.Transaction transaction);

    @Update
    void update(com.example.trackifytheexpensemanager.data.model.Transaction transaction);

    @Delete
    void delete(com.example.trackifytheexpensemanager.data.model.Transaction transaction);

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    void deleteById(int transactionId);

    /**
     * Get all transactions with category data using @Relation
     */
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<TransactionWithCategory>> getTransactionsWithCategory();

    /**
     * Get transactions by date range with category data
     */
    @Transaction
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithCategory>> getTransactionsByDateRange(long startDate, long endDate);

    /**
     * Get transactions by type with category data
     */
    @Transaction
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC")
    LiveData<List<TransactionWithCategory>> getTransactionsByType(String type);

    /**
     * Get transactions by category with category data
     */
    @Transaction
    @Query("SELECT * FROM transactions WHERE category_id = :categoryId ORDER BY date DESC")
    LiveData<List<TransactionWithCategory>> getTransactionsByCategory(int categoryId);

    /**
     * Get recent transactions (last N)
     */
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    LiveData<List<TransactionWithCategory>> getRecentTransactions(int limit);

    /**
     * Search transactions by note or category name
     */
    @Transaction
    @Query("SELECT * FROM transactions WHERE " +
           "note LIKE '%' || :searchQuery || '%' OR " +
           "category_id IN (SELECT id FROM categories WHERE name LIKE '%' || :searchQuery || '%') " +
           "ORDER BY date DESC")
    LiveData<List<TransactionWithCategory>> searchTransactions(String searchQuery);

    /**
     * Get total amount by type and date range
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND date >= :startDate AND date <= :endDate")
    LiveData<Double> getTotalByTypeAndDateRange(String type, long startDate, long endDate);

    /**
     * Get total expense for current month (for dashboard)
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Expense' AND date >= :startOfMonth")
    LiveData<Double> getTotalExpenseForMonth(long startOfMonth);

    /**
     * Get total income for current month (for dashboard)
     */
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Income' AND date >= :startOfMonth")
    LiveData<Double> getTotalIncomeForMonth(long startOfMonth);

    /**
     * Get transaction count
     */
    @Query("SELECT COUNT(*) FROM transactions")
    LiveData<Integer> getTransactionCount();

    /**
     * Get transaction count (synchronous)
     */
    @Query("SELECT COUNT(*) FROM transactions")
    int getTransactionCountSync();

    /**
     * Delete all transactions
     */
    @Query("DELETE FROM transactions")
    void deleteAll();
}
