package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.data.model.CategoryBudgetStatus;

import java.util.List;

/**
 * CategoryDao - Data Access Object for Category operations
 * 
 * @author Trackify Team
 */
@Dao
public interface CategoryDao {

    @Insert
    long insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);

    /**
     * Get all categories
     */
    @Query("SELECT * FROM categories ORDER BY name ASC")
    LiveData<List<Category>> getAllCategories();

    /**
     * Get category by ID
     */
    @Query("SELECT * FROM categories WHERE id = :categoryId")
    LiveData<Category> getCategoryById(int categoryId);

    /**
     * Get main categories (parentId is NULL)
     */
    @Query("SELECT * FROM categories WHERE parent_id IS NULL ORDER BY name ASC")
    LiveData<List<Category>> getMainCategories();

    /**
     * Get subcategories for a specific parent
     */
    @Query("SELECT * FROM categories WHERE parent_id = :parentId ORDER BY name ASC")
    LiveData<List<Category>> getSubcategories(int parentId);

    /**
     * Get categories by type (Income/Expense)
     */
    @Query("SELECT * FROM categories WHERE type = :type ORDER BY name ASC")
    LiveData<List<Category>> getCategoriesByType(String type);

    /**
     * Get main categories by type
     */
    @Query("SELECT * FROM categories WHERE type = :type AND parent_id IS NULL ORDER BY name ASC")
    LiveData<List<Category>> getMainCategoriesByType(String type);

    /**
     * Search categories by name
     */
    @Query("SELECT * FROM categories WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    LiveData<List<Category>> searchCategories(String searchQuery);

    /**
     * Get category count (for seeding check)
     */
    @Query("SELECT COUNT(*) FROM categories")
    int getCategoryCount();

    /**
     * Delete all categories
     */
    @Query("DELETE FROM categories")
    void deleteAll();

    /**
     * Get categories with budget status for current month
     * Only returns categories that have a budget set (budget_limit > 0)
     * Calculates total spent from transactions in current month
     */
    @Query("SELECT categories.*, " +
           "COALESCE((SELECT SUM(amount) FROM transactions " +
           "WHERE category_id = categories.id " +
           "AND type = 'Expense' " +
           "AND strftime('%Y-%m', date/1000, 'unixepoch') = strftime('%Y-%m', 'now')), 0) as totalSpent " +
           "FROM categories " +
           "WHERE budget_limit > 0 " +
           "ORDER BY name ASC")
    LiveData<List<CategoryBudgetStatus>> getCategoriesWithBudget();
}
