package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.trackifytheexpensemanager.data.model.SavingGoal;

import java.util.List;

/**
 * SavingGoalDao - Database operations for saving goals
 * 
 * @author Trackify Team
 */
@Dao
public interface SavingGoalDao {

    @Insert
    long insert(SavingGoal goal);

    @Update
    void update(SavingGoal goal);

    @Delete
    void delete(SavingGoal goal);

    @Query("SELECT * FROM saving_goals ORDER BY created_at DESC")
    LiveData<List<SavingGoal>> getAllGoals();

    @Query("SELECT * FROM saving_goals ORDER BY created_at DESC")
    List<SavingGoal> getAllGoalsSync();

    @Query("SELECT * FROM saving_goals WHERE id = :goalId")
    LiveData<SavingGoal> getGoalById(long goalId);

    @Query("UPDATE saving_goals SET saved_amount = saved_amount + :amount WHERE id = :goalId")
    void addMoney(long goalId, double amount);

    @Query("SELECT SUM(target_amount) FROM saving_goals")
    LiveData<Double> getTotalTargetAmount();

    @Query("SELECT SUM(saved_amount) FROM saving_goals")
    LiveData<Double> getTotalSavedAmount();

    @Query("SELECT COUNT(*) FROM saving_goals WHERE saved_amount >= target_amount")
    LiveData<Integer> getCompletedGoalsCount();
}
