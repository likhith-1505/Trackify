package com.example.trackifytheexpensemanager.utils;

import com.example.trackifytheexpensemanager.R;

/**
 * CategoryIconHelper - Maps category names to vector drawable resources
 * 
 * @author Trackify Team
 */
public class CategoryIconHelper {

    /**
     * Get the drawable resource ID for a category name
     * 
     * @param categoryName The name of the category
     * @return Drawable resource ID
     */
    public static int getIconResource(String categoryName) {
        if (categoryName == null) {
            return R.drawable.ic_cat_general;
        }
        
        switch (categoryName.toLowerCase().trim()) {
            case "food":
                return R.drawable.ic_cat_food;
            case "business":
                return R.drawable.ic_cat_business;
            case "salary":
            case "income":
                return R.drawable.ic_cat_salary;
            case "shopping":
            case "shop":
                return R.drawable.ic_cat_shopping;
            case "transport":
            case "transportation":
            case "travel":
                return R.drawable.ic_cat_transport;
            case "health":
            case "healthcare":
            case "medical":
                return R.drawable.ic_cat_health;
            case "entertainment":
            case "fun":
            case "leisure":
                return R.drawable.ic_cat_entertainment;
            case "general":
            default:
                return R.drawable.ic_cat_general;
        }
    }
    
    /**
     * Get a color-coded tint for category icons based on type
     * 
     * @param categoryType "Income" or "Expense"
     * @return Color resource ID
     */
    public static int getIconTint(String categoryType) {
        if ("Income".equalsIgnoreCase(categoryType)) {
            return R.color.income_green;
        } else {
            return R.color.matte_gold;
        }
    }
}
