package com.example.trackifytheexpensemanager.utils;

import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * FilterHelper - Utility for filtering transactions
 * 
 * @author Trackify Team
 */
public class FilterHelper {

    /**
     * Filter transactions by search query
     * Searches in: note, category name, amount
     */
    public static List<TransactionWithCategory> filterBySearch(
            List<TransactionWithCategory> transactions, String query) {
        
        if (query == null || query.trim().isEmpty()) {
            return transactions;
        }

        List<TransactionWithCategory> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();

        for (TransactionWithCategory txn : transactions) {
            // Search in note
            String note = txn.getTransaction().getNote();
            if (note != null && note.toLowerCase().contains(lowerQuery)) {
                filtered.add(txn);
                continue;
            }

            // Search in category name
            String category = txn.getCategoryName();
            if (category != null && category.toLowerCase().contains(lowerQuery)) {
                filtered.add(txn);
                continue;
            }

            // Search in amount (convert to string)
            String amount = String.valueOf(txn.getTransaction().getAmount());
            if (amount.contains(lowerQuery)) {
                filtered.add(txn);
            }
        }

        return filtered;
    }

    /**
     * Filter transactions by date range
     */
    public static List<TransactionWithCategory> filterByDateRange(
            List<TransactionWithCategory> transactions, long startDate, long endDate) {
        
        List<TransactionWithCategory> filtered = new ArrayList<>();

        for (TransactionWithCategory txn : transactions) {
            long txnDate = txn.getTransaction().getDate();
            if (txnDate >= startDate && txnDate <= endDate) {
                filtered.add(txn);
            }
        }

        return filtered;
    }

    /**
     * Filter transactions by type
     */
    public static List<TransactionWithCategory> filterByType(
            List<TransactionWithCategory> transactions, String type) {
        
        if (type == null || type.isEmpty()) {
            return transactions;
        }

        List<TransactionWithCategory> filtered = new ArrayList<>();

        for (TransactionWithCategory txn : transactions) {
            if (type.equals(txn.getTransaction().getType())) {
                filtered.add(txn);
            }
        }

        return filtered;
    }

    /**
     * Combined filter: search + date range + type
     */
    public static List<TransactionWithCategory> applyFilters(
            List<TransactionWithCategory> transactions,
            String searchQuery,
            Long startDate,
            Long endDate,
            String type) {
        
        List<TransactionWithCategory> result = transactions;

        // Apply search filter
        if (searchQuery != null && !searchQuery.isEmpty()) {
            result = filterBySearch(result, searchQuery);
        }

        // Apply date range filter
        if (startDate != null && endDate != null) {
            result = filterByDateRange(result, startDate, endDate);
        }

        // Apply type filter
        if (type != null && !type.isEmpty()) {
            result = filterByType(result, type);
        }

        return result;
    }
}
