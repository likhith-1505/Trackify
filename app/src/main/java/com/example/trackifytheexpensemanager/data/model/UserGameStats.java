package com.example.trackifytheexpensemanager.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * UserGameStats - Entity for gamification system
 * Single row entity (id=0) to track user's game progress
 * 
 * Features:
 * - XP and Level progression
 * - Coins for achievements
 * - Daily streak tracking
 * - Level-up system with increasing XP requirements
 * 
 * @author Trackify Team
 */
@Entity(tableName = "user_game_stats")
public class UserGameStats {

    @PrimaryKey
    private int id; // Always 0 (single row)

    @ColumnInfo(name = "level")
    private int level;

    @ColumnInfo(name = "current_xp")
    private int currentXP;

    @ColumnInfo(name = "target_xp")
    private int targetXP;

    @ColumnInfo(name = "coins")
    private int coins;

    @ColumnInfo(name = "current_streak")
    private int currentStreak;

    @ColumnInfo(name = "last_login_date")
    private long lastLoginDate; // Timestamp in milliseconds

    // Constructor
    public UserGameStats() {
        this.id = 0; // Single row
        this.level = 1;
        this.currentXP = 0;
        this.targetXP = 1000;
        this.coins = 0;
        this.currentStreak = 0;
        this.lastLoginDate = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCurrentXP() {
        return currentXP;
    }

    public void setCurrentXP(int currentXP) {
        this.currentXP = currentXP;
    }

    public int getTargetXP() {
        return targetXP;
    }

    public void setTargetXP(int targetXP) {
        this.targetXP = targetXP;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public long getLastLoginDate() {
        return lastLoginDate;
    }

    public void setLastLoginDate(long lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    /**
     * Calculate XP progress percentage
     */
    public int getXPProgressPercentage() {
        if (targetXP == 0) return 0;
        return (int) ((currentXP * 100.0) / targetXP);
    }

    /**
     * Get remaining XP needed for next level
     */
    public int getRemainingXP() {
        return Math.max(0, targetXP - currentXP);
    }
}
