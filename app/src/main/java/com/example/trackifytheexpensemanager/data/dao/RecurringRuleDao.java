package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.trackifytheexpensemanager.data.model.RecurringRule;

import java.util.List;

/**
 * RecurringRuleDao - Data Access Object for RecurringRule operations
 * 
 * @author Trackify Team
 */
@Dao
public interface RecurringRuleDao {

    @Insert
    long insert(RecurringRule recurringRule);

    @Update
    void update(RecurringRule recurringRule);

    @Delete
    void delete(RecurringRule recurringRule);

    /**
     * Get all recurring rules
     */
    @Query("SELECT * FROM recurring_rules ORDER BY next_run_date ASC")
    LiveData<List<RecurringRule>> getAllRecurringRules();

    /**
     * Get active recurring rules
     */
    @Query("SELECT * FROM recurring_rules WHERE is_active = 1 ORDER BY next_run_date ASC")
    LiveData<List<RecurringRule>> getActiveRecurringRules();

    /**
     * Get rules that need to be processed (next run date <= current time)
     */
    @Query("SELECT * FROM recurring_rules WHERE is_active = 1 AND next_run_date <= :currentTime")
    List<RecurringRule> getRulesDueForProcessing(long currentTime);

    /**
     * Get recurring rules by type
     */
    @Query("SELECT * FROM recurring_rules WHERE type = :type ORDER BY next_run_date ASC")
    LiveData<List<RecurringRule>> getRecurringRulesByType(String type);

    /**
     * Get recurring rule by ID
     */
    @Query("SELECT * FROM recurring_rules WHERE id = :ruleId")
    LiveData<RecurringRule> getRecurringRuleById(int ruleId);

    /**
     * Delete all recurring rules
     */
    @Query("DELETE FROM recurring_rules")
    void deleteAll();
}
