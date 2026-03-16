package com.example.trackifytheexpensemanager.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.trackifytheexpensemanager.data.model.Transaction;
import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;
import com.example.trackifytheexpensemanager.data.model.CategoryBudgetStatus;
import com.example.trackifytheexpensemanager.data.repository.ExpenseRepository;

import java.util.Calendar;
import java.util.List;

/**
 * HomeViewModel - ViewModel for Home/Dashboard screen
 * 
 * @author Trackify Team
 */
public class HomeViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final LiveData<List<TransactionWithCategory>> recentTransactions;
    private final LiveData<Double> totalIncome;
    private final LiveData<Double> totalExpense;
    private final LiveData<List<CategoryBudgetStatus>> categoriesWithBudget;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = new ExpenseRepository(application);
        
        // Get start of current month
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startOfMonth = calendar.getTimeInMillis();
        
        // Load data
        recentTransactions = repository.getRecentTransactions(10);
        totalIncome = repository.getTotalIncomeForMonth(startOfMonth);
        totalExpense = repository.getTotalExpenseForMonth(startOfMonth);
        categoriesWithBudget = repository.getCategoriesWithBudget();
    }

    public LiveData<List<TransactionWithCategory>> getRecentTransactions() {
        return recentTransactions;
    }

    public LiveData<Double> getTotalIncome() {
        return totalIncome;
    }

    public LiveData<Double> getTotalExpense() {
        return totalExpense;
    }
    
    public LiveData<List<CategoryBudgetStatus>> getCategoriesWithBudget() {
        return categoriesWithBudget;
    }
    
    public LiveData<List<com.example.trackifytheexpensemanager.data.model.Category>> getCategoriesByType(String type) {
        return repository.getCategoriesByType(type);
    }
    
    public LiveData<List<com.example.trackifytheexpensemanager.data.model.Category>> getAllCategories() {
        return repository.getAllCategories();
    }
    
    public LiveData<List<TransactionWithCategory>> getTransactionsWithCategory() {
        return repository.getTransactionsWithCategory();
    }
    
    public LiveData<List<TransactionWithCategory>> searchTransactions(String searchQuery) {
        return repository.searchTransactions(searchQuery);
    }
    
    public void insertTransaction(Transaction transaction, ExpenseRepository.OnInsertListener listener) {
        repository.insertTransaction(transaction, listener);
    }

    public void updateTransaction(Transaction transaction, ExpenseRepository.OnUpdateListener listener) {
        repository.updateTransaction(transaction, listener);
    }

    public void deleteTransaction(int transactionId, ExpenseRepository.OnDeleteListener listener) {
        repository.deleteTransaction(transactionId, listener);
    }

    public void insertCategory(com.example.trackifytheexpensemanager.data.model.Category category, ExpenseRepository.OnInsertListener listener) {
        repository.insertCategory(category, listener);
    }

    public void updateCategory(com.example.trackifytheexpensemanager.data.model.Category category) {
        repository.updateCategory(category);
    }

    public void deleteCategory(com.example.trackifytheexpensemanager.data.model.Category category) {
        repository.deleteCategory(category);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.shutdown();
    }
}
