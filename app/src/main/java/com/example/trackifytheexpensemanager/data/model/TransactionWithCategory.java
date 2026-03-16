package com.example.trackifytheexpensemanager.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * TransactionWithCategory - POJO for @Relation queries
 * 
 * Automatically fetches Category data alongside Transaction
 * For efficient list displays with category names and colors
 * 
 * @author Trackify Team
 */
public class TransactionWithCategory {

    @Embedded
    private Transaction transaction;

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    private Category category;

    // Constructors
    public TransactionWithCategory() {
    }

    // Getters and Setters
    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Convenience method to get category name
     */
    public String getCategoryName() {
        return category != null ? category.getName() : "Unknown";
    }

    /**
     * Convenience method to get category color
     */
    public String getCategoryColor() {
        return category != null ? category.getColor() : "#FFFFFF";
    }

    /**
     * Convenience method to get category icon
     */
    public String getCategoryIcon() {
        return category != null ? category.getIconName() : "";
    }
}
