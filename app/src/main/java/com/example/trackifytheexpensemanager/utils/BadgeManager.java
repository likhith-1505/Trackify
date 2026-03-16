package com.example.trackifytheexpensemanager.utils;

import android.content.Context;

import com.example.trackifytheexpensemanager.data.dao.TransactionDao;
import com.example.trackifytheexpensemanager.data.dao.UnlockedBadgeDao;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.data.model.UnlockedBadge;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * BadgeManager - Manages badge unlock logic with persistent storage
 * 
 * Features:
 * - Checks unlock conditions for each badge
 * - Persists unlocked badges in database
 * - Detects new badge unlocks
 * - Returns list of badges with unlock status
 * 
 * @author Trackify Team
 */
public class BadgeManager {

    private final Context context;
    private final GamificationManager gamificationManager;
    private final TransactionDao transactionDao;
    private final UnlockedBadgeDao unlockedBadgeDao;

    public interface OnBadgesLoadedListener {
        void onBadgesLoaded(List<Badge> badges);
    }

    public interface OnBadgeUnlockedListener {
        void onBadgeUnlocked(List<Badge> badges);
    }

    public BadgeManager(Context context) {
        this.context = context;
        AppDatabase db = AppDatabase.getInstance(context);
        this.gamificationManager = GamificationManager.getInstance(context);
        this.transactionDao = db.transactionDao();
        this.unlockedBadgeDao = db.unlockedBadgeDao();
    }

    /**
     * Get all badges with their unlock status (from database)
     */
    public void getBadges(OnBadgesLoadedListener listener) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Badge> badges = new ArrayList<>();
            
            // Get game stats
            UserGameStats stats = gamificationManager.getDao().getGameStatsSync();
            if (stats == null) {
                stats = new UserGameStats();
            }
            
            // Get transaction count
            int transactionCount = transactionDao.getTransactionCountSync();
            
            // Badge 1: Novice - First Transaction
            boolean noviceUnlocked = unlockedBadgeDao.isBadgeUnlocked("novice") > 0;
            if (!noviceUnlocked && transactionCount >= 1) {
                unlockBadge("novice");
                noviceUnlocked = true;
            }
            badges.add(new Badge(
                "novice",
                "Novice",
                "First Transaction",
                "🎯",
                noviceUnlocked,
                Badge.BadgeType.NOVICE
            ));
            
            // Badge 2: Saver - 10 Transactions
            boolean saverUnlocked = unlockedBadgeDao.isBadgeUnlocked("saver") > 0;
            if (!saverUnlocked && transactionCount >= 10) {
                unlockBadge("saver");
                saverUnlocked = true;
            }
            badges.add(new Badge(
                "saver",
                "Saver",
                "10 Transactions",
                "💰",
                saverUnlocked,
                Badge.BadgeType.SAVER
            ));
            
            // Badge 3: Sniper - Reach Level 3
            boolean sniperUnlocked = unlockedBadgeDao.isBadgeUnlocked("sniper") > 0;
            if (!sniperUnlocked && stats.getLevel() >= 3) {
                unlockBadge("sniper");
                sniperUnlocked = true;
            }
            badges.add(new Badge(
                "sniper",
                "Sniper",
                "Reach Level 3",
                "🎯",
                sniperUnlocked,
                Badge.BadgeType.SNIPER
            ));
            
            // Badge 4: Legend - 30 Day Streak
            boolean legendUnlocked = unlockedBadgeDao.isBadgeUnlocked("legend") > 0;
            if (!legendUnlocked && stats.getCurrentStreak() >= 30) {
                unlockBadge("legend");
                legendUnlocked = true;
            }
            badges.add(new Badge(
                "legend",
                "Legend",
                "30 Day Streak",
                "🔥",
                legendUnlocked,
                Badge.BadgeType.LEGEND
            ));
            
            // Badge 5: Rich - 1000 Coins
            boolean richUnlocked = unlockedBadgeDao.isBadgeUnlocked("rich") > 0;
            if (!richUnlocked && stats.getCoins() >= 1000) {
                unlockBadge("rich");
                richUnlocked = true;
            }
            badges.add(new Badge(
                "rich",
                "Rich",
                "Earn 1000 Coins",
                "🪙",
                richUnlocked,
                Badge.BadgeType.SAVER
            ));
            
            // Badge 6: Pro - Level 5
            boolean proUnlocked = unlockedBadgeDao.isBadgeUnlocked("pro") > 0;
            if (!proUnlocked && stats.getLevel() >= 5) {
                unlockBadge("pro");
                proUnlocked = true;
            }
            badges.add(new Badge(
                "pro",
                "Pro",
                "Reach Level 5",
                "⭐",
                proUnlocked,
                Badge.BadgeType.NOVICE
            ));
            
            // Return badges on main thread
            if (listener != null) {
                listener.onBadgesLoaded(badges);
            }
        });
    }
    
    /**
     * Unlock a badge and save to database
     * Triggers global celebration event
     */
    private void unlockBadge(String badgeId) {
        UnlockedBadge badge = new UnlockedBadge(badgeId, System.currentTimeMillis(), false);
        unlockedBadgeDao.insert(badge);
        
        // Trigger global celebration event
        Badge badgeObject = getBadgeById(badgeId);
        if (badgeObject != null) {
            gamificationManager.unlockBadge(badgeObject);
        }
    }

    /**
     * Check if user should unlock a specific badge
     * Call this after important actions (transaction add, level up, etc.)
     * Returns newly unlocked badges that haven't been notified yet
     */
    public void checkBadgeUnlocks(OnBadgeUnlockedListener listener) {
        Executors.newSingleThreadExecutor().execute(() -> {
            // Get all unnotified badges
            List<UnlockedBadge> unnotifiedBadges = unlockedBadgeDao.getUnnotifiedBadges();
            
            if (!unnotifiedBadges.isEmpty()) {
                List<Badge> newlyUnlocked = new ArrayList<>();
                
                for (UnlockedBadge unlockedBadge : unnotifiedBadges) {
                    // Get badge details
                    Badge badge = getBadgeById(unlockedBadge.getBadgeId());
                    if (badge != null) {
                        newlyUnlocked.add(badge);
                    }
                    
                    // Mark as notified
                    unlockedBadgeDao.markAsNotified(unlockedBadge.getBadgeId());
                }
                
                if (listener != null && !newlyUnlocked.isEmpty()) {
                    listener.onBadgeUnlocked(newlyUnlocked);
                }
            }
        });
    }
    
    /**
     * Get badge details by ID
     */
    private Badge getBadgeById(String badgeId) {
        switch (badgeId) {
            case "novice":
                return new Badge("novice", "Novice", "First Transaction", "🎯", true, Badge.BadgeType.NOVICE);
            case "saver":
                return new Badge("saver", "Saver", "10 Transactions", "💰", true, Badge.BadgeType.SAVER);
            case "sniper":
                return new Badge("sniper", "Sniper", "Reach Level 3", "🎯", true, Badge.BadgeType.SNIPER);
            case "legend":
                return new Badge("legend", "Legend", "30 Day Streak", "🔥", true, Badge.BadgeType.LEGEND);
            case "rich":
                return new Badge("rich", "Rich", "Earn 1000 Coins", "🪙", true, Badge.BadgeType.SAVER);
            case "pro":
                return new Badge("pro", "Pro", "Reach Level 5", "⭐", true, Badge.BadgeType.NOVICE);
            default:
                return null;
        }
    }
}
