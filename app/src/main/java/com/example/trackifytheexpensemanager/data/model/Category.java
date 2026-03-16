package com.example.trackifytheexpensemanager.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Category Entity - Represents expense/income categories
 * 
 * Features:
 * - Hierarchical structure (Main categories and Subcategories)
 * - Custom icons and colors
 * - Type-based categorization (Income/Expense)
 * 
 * @author Trackify Team
 */
@Entity(
    tableName = "categories",
    indices = {
        @Index(value = "parent_id"),
        @Index(value = {"name", "type"}, unique = true)
    }
)
public class Category {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "icon_name")
    private String iconName;

    @ColumnInfo(name = "color")
    private String color;

    /**
     * Type: "Income" or "Expense"
     */
    @ColumnInfo(name = "type")
    private String type;

    /**
     * Parent Category ID
     * NULL = Main Category
     * NOT NULL = Subcategory
     */
    @ColumnInfo(name = "parent_id")
    private Integer parentId;

    /**
     * Monthly budget limit for this category
     * 0.0 = No budget set
     */
    @ColumnInfo(name = "budget_limit")
    private double budgetLimit;

    // Constructors
    public Category() {
        this.budgetLimit = 0.0;
    }

    @Ignore
    public Category(String name, String iconName, String color, String type, Integer parentId) {
        this.name = name;
        this.iconName = iconName;
        this.color = color;
        this.type = type;
        this.parentId = parentId;
        this.budgetLimit = 0.0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public double getBudgetLimit() {
        return budgetLimit;
    }

    public void setBudgetLimit(double budgetLimit) {
        this.budgetLimit = budgetLimit;
    }

    /**
     * Check if this is a main category
     */
    public boolean isMainCategory() {
        return parentId == null;
    }

    /**
     * Check if this is a subcategory
     */
    public boolean isSubcategory() {
        return parentId != null;
    }

    /**
     * Check if budget is set
     */
    public boolean hasBudget() {
        return budgetLimit > 0;
    }
}
