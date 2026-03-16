package com.example.trackifytheexpensemanager.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.trackifytheexpensemanager.data.dao.SavingGoalDao;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;

import java.util.List;
import java.util.concurrent.Executors;

/**
 * SavingsViewModel - ViewModel for Savings Goals
 * 
 * Features:
 * - LiveData for reactive UI updates
 * - CRUD operations with background execution
 * - Aggregate queries (totals, completed count)
 * - Add money to goals
 * 
 * @author Trackify Team
 */
public class SavingsViewModel extends AndroidViewModel {

    private final SavingGoalDao savingGoalDao;
    private final LiveData<List<SavingGoal>> allGoals;

    public SavingsViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        savingGoalDao = database.savingGoalDao();
        allGoals = savingGoalDao.getAllGoals();
    }

    /**
     * Get all saving goals as LiveData
     */
    public LiveData<List<SavingGoal>> getAllGoals() {
        return allGoals;
    }

    /**
     * Get a specific saving goal by ID
     */
    public LiveData<SavingGoal> getGoalById(long goalId) {
        return savingGoalDao.getGoalById(goalId);
    }

    /**
     * Get total target amount across all goals
     */
    public LiveData<Double> getTotalTargetAmount() {
        return savingGoalDao.getTotalTargetAmount();
    }

    /**
     * Get total saved amount across all goals
     */
    public LiveData<Double> getTotalSavedAmount() {
        return savingGoalDao.getTotalSavedAmount();
    }

    /**
     * Get count of completed goals
     */
    public LiveData<Integer> getCompletedGoalsCount() {
        return savingGoalDao.getCompletedGoalsCount();
    }

    /**
     * Insert a new saving goal
     */
    public void insert(SavingGoal savingGoal) {
        Executors.newSingleThreadExecutor().execute(() -> 
            savingGoalDao.insert(savingGoal)
        );
    }

    /**
     * Update an existing saving goal
     */
    public void update(SavingGoal savingGoal) {
        Executors.newSingleThreadExecutor().execute(() -> 
            savingGoalDao.update(savingGoal)
        );
    }

    /**
     * Delete a saving goal
     */
    public void delete(SavingGoal savingGoal) {
        Executors.newSingleThreadExecutor().execute(() -> 
            savingGoalDao.delete(savingGoal)
        );
    }

    /**
     * Add money to a specific saving goal
     * 
     * @param goalId The ID of the goal
     * @param amount The amount to add
     */
    public void addMoney(long goalId, double amount) {
        Executors.newSingleThreadExecutor().execute(() -> 
            savingGoalDao.addMoney(goalId, amount)
        );
    }
}
