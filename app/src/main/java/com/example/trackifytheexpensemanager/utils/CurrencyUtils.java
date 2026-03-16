package com.example.trackifytheexpensemanager.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * CurrencyUtils - Helper for Indian Rupee currency formatting
 * 
 * Provides consistent currency formatting across the app
 * Format: ₹ 1,00,000 (Indian numbering system with lakhs)
 * 
 * @author Trackify Team
 */
public class CurrencyUtils {

    private static final Locale INDIAN_LOCALE = new Locale("en", "IN");
    private static final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(INDIAN_LOCALE);

    /**
     * Format amount as Indian Rupee currency
     * 
     * @param amount The amount to format
     * @return Formatted string like "₹1,00,000.00"
     */
    public static String format(double amount) {
        return currencyFormatter.format(amount);
    }

    /**
     * Format amount without decimal places
     * 
     * @param amount The amount to format
     * @return Formatted string like "₹1,00,000"
     */
    public static String formatWithoutDecimals(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(INDIAN_LOCALE);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(amount);
    }

    /**
     * Format amount with custom prefix (+ for income, - for expense)
     * 
     * @param amount The amount to format
     * @param isIncome Whether this is income (+ prefix) or expense (- prefix)
     * @return Formatted string like "+ ₹1,00,000" or "- ₹1,00,000"
     */
    public static String formatWithSign(double amount, boolean isIncome) {
        String formatted = formatWithoutDecimals(amount);
        String prefix = isIncome ? "+ " : "- ";
        
        // Remove currency symbol and add it back with prefix
        formatted = formatted.replace("₹", "");
        return prefix + "₹" + formatted.trim();
    }

    /**
     * Format amount for display with proper symbol placement
     * 
     * @param amount The amount to format
     * @return Formatted string like "₹ 1,00,000"
     */
    public static String formatForDisplay(double amount) {
        String formatted = formatWithoutDecimals(amount);
        // Ensure space after rupee symbol for better readability
        return formatted.replace("₹", "₹ ");
    }

    /**
     * Parse formatted currency string back to double
     * 
     * @param formattedAmount The formatted string
     * @return The numeric amount
     */
    public static double parse(String formattedAmount) {
        try {
            // Remove currency symbol, spaces, and commas
            String cleaned = formattedAmount
                .replace("₹", "")
                .replace(",", "")
                .replace("+", "")
                .replace("-", "")
                .trim();
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Get compact format for large amounts
     * Example: 1,50,000 -> 1.5L
     * 
     * @param amount The amount to format
     * @return Compact formatted string
     */
    public static String formatCompact(double amount) {
        if (amount >= 10000000) { // 1 Crore
            return String.format(INDIAN_LOCALE, "₹ %.1fCr", amount / 10000000);
        } else if (amount >= 100000) { // 1 Lakh
            return String.format(INDIAN_LOCALE, "₹ %.1fL", amount / 100000);
        } else if (amount >= 1000) { // 1 Thousand
            return String.format(INDIAN_LOCALE, "₹ %.1fK", amount / 1000);
        } else {
            return formatWithoutDecimals(amount);
        }
    }
}
