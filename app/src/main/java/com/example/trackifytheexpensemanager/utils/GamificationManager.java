package com.example.trackifytheexpensemanager.utils;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.example.trackifytheexpensemanager.data.dao.UserGameStatsDao;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;

import java.util.Calendar;
import java.util.concurrent.Executors;

/**
 * GamificationManager - Singleton manager for game mechanics
 * 
 * Features:
 * - XP and level progression
 * - Coin rewards
 * - Daily streak tracking
 * - Level-up system with 20% XP increase per level
 * - Global badge unlock event bus
 * 
 * @author Trackify Team
 */
public class GamificationManager {

    private static GamificationManager instance;
    private final UserGameStatsDao gameStatsDao;
    private UserGameStats currentStats;
    private OnLevelUpListener levelUpListener;
    
    // Global event bus for badge unlocks (observed by MainActivity)
    private final MutableLiveData<Badge> unlockedBadgeEvent = new MutableLiveData<>();

    public interface OnLevelUpListener {
        void onLevelUp(int newLevel, int coinsAwarded);
    }

    private GamificationManager(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        gameStatsDao = db.userGameStatsDao();
        initializeStats();
    }

    public static synchronized GamificationManager getInstance(Context context) {
        if (instance == null) {
            instance = new GamificationManager(context.getApplicationContext());
        }
        return instance;
    }

    public void setOnLevelUpListener(OnLevelUpListener listener) {
        this.levelUpListener = listener;
    }

    /**
     * Initialize game stats if not exists
     */
    private void initializeStats() {
        Executors.newSingleThreadExecutor().execute(() -> {
            currentStats = gameStatsDao.getGameStatsSync();
            if (currentStats == null) {
                currentStats = new UserGameStats();
                gameStatsDao.insert(currentStats);
            }
        });
    }

    /**
     * Add XP to user's progress
     * Handles level-up logic automatically
     * 
     * @param amount XP to add
     * @return true if user leveled up, false otherwise
     */
    public boolean addXP(int amount) {
        if (currentStats == null) {
            loadStatsSync();
        }

        currentStats.setCurrentXP(currentStats.getCurrentXP() + amount);

        // Check for level up
        boolean leveledUp = false;
        while (currentStats.getCurrentXP() >= currentStats.getTargetXP()) {
            levelUp();
            leveledUp = true;
        }

        // Update database
        updateStatsInDatabase();

        return leveledUp;
    }

    /**
     * Handle level up logic
     */
    private void levelUp() {
        // Increment level
        int newLevel = currentStats.getLevel() + 1;
        currentStats.setLevel(newLevel);

        // Reset current XP (carry over excess)
        int excessXP = currentStats.getCurrentXP() - currentStats.getTargetXP();
        currentStats.setCurrentXP(excessXP);

        // Increase target XP by 20%
        int newTargetXP = (int) (currentStats.getTargetXP() * 1.2);
        currentStats.setTargetXP(newTargetXP);

        // Award coins (100 coins per level)
        int coinsAwarded = newLevel * 100;
        currentStats.setCoins(currentStats.getCoins() + coinsAwarded);

        // Notify listener
        if (levelUpListener != null) {
            levelUpListener.onLevelUp(newLevel, coinsAwarded);
        }
    }

    /**
     * Update daily login streak
     * Call this in MainActivity.onCreate()
     */
    public void updateStreak() {
        Executors.newSingleThreadExecutor().execute(() -> {
            // 1. Get current data
            UserGameStats stats = gameStatsDao.getGameStatsSync();
            
            // Handle First Time User (Missing Record)
            if (stats == null) {
                stats = new UserGameStats();
                stats.setId(0); // Singleton ID
                stats.setCurrentStreak(1); // Force start at 1
                stats.setLastLoginDate(System.currentTimeMillis());
                gameStatsDao.insert(stats);
                currentStats = stats;
                return; // Done
            }

            // 2. Compare Dates (Strip time, compare Days only)
            Calendar currentCal = Calendar.getInstance();
            Calendar lastLoginCal = Calendar.getInstance();
            lastLoginCal.setTimeInMillis(stats.getLastLoginDate());

            boolean isSameDay = currentCal.get(Calendar.YEAR) == lastLoginCal.get(Calendar.YEAR) &&
                                currentCal.get(Calendar.DAY_OF_YEAR) == lastLoginCal.get(Calendar.DAY_OF_YEAR);

            if (isSameDay) {
                // Already logged in today.
                // FIX: If streak is somehow 0, force it to 1.
                if (stats.getCurrentStreak() == 0) {
                    stats.setCurrentStreak(1);
                    gameStatsDao.update(stats);
                    currentStats = stats;
                }
                return;
            }

            // Check if yesterday
            currentCal.add(Calendar.DAY_OF_YEAR, -1); // Subtract 1 day
            boolean isYesterday = currentCal.get(Calendar.YEAR) == lastLoginCal.get(Calendar.YEAR) &&
                                  currentCal.get(Calendar.DAY_OF_YEAR) == lastLoginCal.get(Calendar.DAY_OF_YEAR);

            if (isYesterday) {
                // Streak continues!
                stats.setCurrentStreak(stats.getCurrentStreak() + 1);
                
                // Award streak bonus coins (10 coins per day)
                int streakBonus = 10 * stats.getCurrentStreak();
                stats.setCoins(stats.getCoins() + streakBonus);
            } else {
                // Missed a day (Broken Streak) -> Reset to 1
                stats.setCurrentStreak(1);
            }

            // 3. Save Updates
            stats.setLastLoginDate(System.currentTimeMillis());
            gameStatsDao.update(stats);
            currentStats = stats;
        });
    }

    /**
     * Add coins to user's balance
     */
    public void addCoins(int amount) {
        if (currentStats == null) {
            loadStatsSync();
        }

        currentStats.setCoins(currentStats.getCoins() + amount);
        
        Executors.newSingleThreadExecutor().execute(() -> {
            gameStatsDao.addCoins(amount);
        });
    }

    /**
     * Get current stats synchronously
     */
    private void loadStatsSync() {
        currentStats = gameStatsDao.getGameStatsSync();
        if (currentStats == null) {
            currentStats = new UserGameStats();
            gameStatsDao.insert(currentStats);
        }
    }

    /**
     * Update stats in database
     */
    private void updateStatsInDatabase() {
        Executors.newSingleThreadExecutor().execute(() -> {
            gameStatsDao.updateLevelProgress(
                currentStats.getLevel(),
                currentStats.getCurrentXP(),
                currentStats.getTargetXP()
            );
            gameStatsDao.addCoins(0); // Trigger coins update
        });
    }

    /**
     * Get timestamp for start of today (00:00:00)
     */
    private long getTodayTimestamp() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /**
     * Get day timestamp from a given timestamp
     */
    private long getDayTimestamp(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /**
     * Get current game stats
     */
    public UserGameStats getCurrentStats() {
        return currentStats;
    }

    /**
     * Get DAO for LiveData queries
     */
    public UserGameStatsDao getDao() {
        return gameStatsDao;
    }
    
    /**
     * Get the badge unlock event LiveData (for MainActivity observer)
     */
    public MutableLiveData<Badge> getUnlockedBadgeEvent() {
        return unlockedBadgeEvent;
    }
    
    /**
     * Trigger a badge unlock celebration
     * This posts the badge to the event bus, which MainActivity observes
     */
    public void unlockBadge(Badge badge) {
        unlockedBadgeEvent.postValue(badge);
    }
}
