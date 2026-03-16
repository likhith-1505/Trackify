package com.example.trackifytheexpensemanager.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.trackifytheexpensemanager.data.model.UserGameStats;

/**
 * UserGameStatsDao - Database operations for gamification system
 * 
 * @author Trackify Team
 */
@Dao
public interface UserGameStatsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserGameStats stats);

    @Update
    void update(UserGameStats stats);

    @Query("SELECT * FROM user_game_stats WHERE id = 0 LIMIT 1")
    LiveData<UserGameStats> getGameStats();

    @Query("SELECT * FROM user_game_stats WHERE id = 0 LIMIT 1")
    UserGameStats getGameStatsSync();

    @Query("UPDATE user_game_stats SET current_xp = current_xp + :amount WHERE id = 0")
    void addXP(int amount);

    @Query("UPDATE user_game_stats SET coins = coins + :amount WHERE id = 0")
    void addCoins(int amount);

    @Query("UPDATE user_game_stats SET level = :level, current_xp = :currentXP, target_xp = :targetXP WHERE id = 0")
    void updateLevelProgress(int level, int currentXP, int targetXP);

    @Query("UPDATE user_game_stats SET current_streak = :streak, last_login_date = :timestamp WHERE id = 0")
    void updateStreak(int streak, long timestamp);
}
