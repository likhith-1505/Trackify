package com.example.trackifytheexpensemanager.ui.stats;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.trackifytheexpensemanager.data.dao.DashboardDao;
import com.example.trackifytheexpensemanager.data.repository.ExpenseRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * StatsViewModel - ViewModel for Analytics/Stats screen
 * 
 * @author Trackify Team
 */
public class StatsViewModel extends AndroidViewModel {

    private final ExpenseRepository repository;
    private final LiveData<List<DashboardDao.CategoryExpense>> categoryBreakdown;
    private final LiveData<List<DailyExpense>> weeklyExpenses;

    public StatsViewModel(@NonNull Application application) {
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
        
        // Load category breakdown
        categoryBreakdown = repository.getCategoryExpenseBreakdown(startOfMonth);
        
        // Generate weekly expenses (last 7 days)
        weeklyExpenses = generateWeeklyExpenses();
    }

    public LiveData<List<DashboardDao.CategoryExpense>> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public LiveData<List<DailyExpense>> getWeeklyExpenses() {
        return weeklyExpenses;
    }

    /**
     * Generate weekly expense data for last 7 days
     */
    private LiveData<List<DailyExpense>> generateWeeklyExpenses() {
        // This is a simplified version - in production, you'd query the database
        // for actual daily totals for the last 7 days
        
        return new LiveData<List<DailyExpense>>() {
            @Override
            protected void onActive() {
                super.onActive();
                
                List<DailyExpense> weeklyData = new ArrayList<>();
                Calendar calendar = Calendar.getInstance();
                
                // Start from 6 days ago to today (7 days total)
                calendar.add(Calendar.DAY_OF_YEAR, -6);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                
                for (int i = 0; i < 7; i++) {
                    long startOfDay = calendar.getTimeInMillis();
                    calendar.set(Calendar.HOUR_OF_DAY, 23);
                    calendar.set(Calendar.MINUTE, 59);
                    calendar.set(Calendar.SECOND, 59);
                    long endOfDay = calendar.getTimeInMillis();
                    
                    // Query daily total from repository
                    repository.getTotalByTypeAndDateRange("Expense", startOfDay, endOfDay)
                        .observeForever(total -> {
                            // This is a simplified approach - you'd need better handling
                            double amount = total != null ? total : 0.0;
                            weeklyData.add(new DailyExpense(startOfDay, amount));
                            
                            if (weeklyData.size() == 7) {
                                setValue(weeklyData);
                            }
                        });
                    
                    // Move to next day
                    calendar.add(Calendar.DAY_OF_YEAR, 1);
                    calendar.set(Calendar.HOUR_OF_DAY, 0);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                }
            }
        };
    }

    /**
     * POJO for daily expense data
     */
    public static class DailyExpense {
        public long date;
        public double amount;

        public DailyExpense(long date, double amount) {
            this.date = date;
            this.amount = amount;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.shutdown();
    }
}
