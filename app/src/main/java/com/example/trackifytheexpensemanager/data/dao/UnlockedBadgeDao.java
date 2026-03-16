package com.example.trackifytheexpensemanager.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.trackifytheexpensemanager.data.model.UnlockedBadge;

import java.util.List;

/**
 * UnlockedBadgeDao - Database operations for badge tracking
 * 
 * @author Trackify Team
 */
@Dao
public interface UnlockedBadgeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(UnlockedBadge badge);

    @Query("SELECT * FROM unlocked_badges")
    List<UnlockedBadge> getAllUnlockedBadges();

    @Query("SELECT * FROM unlocked_badges WHERE badge_id = :badgeId LIMIT 1")
    UnlockedBadge getBadge(String badgeId);

    @Query("SELECT COUNT(*) FROM unlocked_badges WHERE badge_id = :badgeId")
    int isBadgeUnlocked(String badgeId);

    @Query("UPDATE unlocked_badges SET is_notified = 1 WHERE badge_id = :badgeId")
    void markAsNotified(String badgeId);

    @Query("SELECT * FROM unlocked_badges WHERE is_notified = 0")
    List<UnlockedBadge> getUnnotifiedBadges();
}
