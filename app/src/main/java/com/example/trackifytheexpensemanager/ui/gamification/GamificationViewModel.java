package com.example.trackifytheexpensemanager.ui.gamification;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.trackifytheexpensemanager.data.model.UserGameStats;
import com.example.trackifytheexpensemanager.utils.GamificationManager;

/**
 * GamificationViewModel - ViewModel for gamification UI
 * 
 * Features:
 * - Expose game stats as LiveData
 * - Provide access to GamificationManager
 * 
 * @author Trackify Team
 */
public class GamificationViewModel extends AndroidViewModel {

    private final GamificationManager gamificationManager;
    private final LiveData<UserGameStats> gameStats;

    public GamificationViewModel(@NonNull Application application) {
        super(application);
        gamificationManager = GamificationManager.getInstance(application);
        gameStats = gamificationManager.getDao().getGameStats();
    }

    public LiveData<UserGameStats> getGameStats() {
        return gameStats;
    }

    public GamificationManager getGamificationManager() {
        return gamificationManager;
    }

    public void addXP(int amount) {
        gamificationManager.addXP(amount);
    }

    public void addCoins(int amount) {
        gamificationManager.addCoins(amount);
    }
}
