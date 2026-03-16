package com.example.trackifytheexpensemanager;

import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.trackifytheexpensemanager.base.BaseActivity;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;
import com.example.trackifytheexpensemanager.databinding.ActivityProfileBinding;
import com.example.trackifytheexpensemanager.ui.adapter.BadgeAdapter;
import com.example.trackifytheexpensemanager.ui.gamification.GamificationViewModel;
import com.example.trackifytheexpensemanager.utils.BadgeManager;

import java.util.List;

/**
 * ProfileActivity - Premium profile screen with gamification stats
 * 
 * Features:
 * - User avatar with level display
 * - XP progress bar to next level
 * - Stats cards (streak, coins)
 * - Achievement badges grid
 * 
 * @author Trackify Team
 */
public class ProfileActivity extends BaseActivity<ActivityProfileBinding> {

    private GamificationViewModel viewModel;
    private BadgeAdapter badgeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected ActivityProfileBinding getViewBinding() {
        return ActivityProfileBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initializeViews() {
        super.initializeViews();
        
        // Setup ViewModel
        viewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        
        // Setup RecyclerView
        badgeAdapter = new BadgeAdapter();
        binding.rvBadges.setLayoutManager(new GridLayoutManager(this, 3));
        binding.rvBadges.setAdapter(badgeAdapter);
        
        // Load badges
        BadgeManager badgeManager = new BadgeManager(this);
        badgeManager.getBadges(badges -> {
            runOnUiThread(() -> badgeAdapter.setBadges(badges));
        });
    }

    @Override
    protected void setupListeners() {
        super.setupListeners();
        
        // Toolbar back button
        binding.toolbar.setNavigationOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            finish();
        });
        
        // Settings button
        binding.btnSettings.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            // Navigate back to MainActivity and select Settings tab
            finish();
        });
        
        // Badge click listener
        badgeAdapter.setOnBadgeClickListener(badge -> {
            String message = badge.isUnlocked() 
                ? "🏆 " + badge.getTitle() + " - " + badge.getDescription()
                : "🔒 " + badge.getTitle() + " - " + badge.getDescription() + " (Locked)";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void observeData() {
        super.observeData();
        
        // Observe game stats
        viewModel.getGameStats().observe(this, this::updateUI);
    }

    /**
     * Update UI with game stats
     */
    private void updateUI(UserGameStats stats) {
        if (stats == null) return;
        
        // Update level title
        binding.tvLevelTitle.setText("Level " + stats.getLevel() + " Budgeter");
        
        // Update XP progress
        binding.tvXpProgress.setText(stats.getCurrentXP() + " / " + stats.getTargetXP() + " XP");
        binding.progressXP.setProgress(stats.getXPProgressPercentage());
        
        // Update streak
        binding.tvStreak.setText(String.valueOf(stats.getCurrentStreak()));
        
        // Update coins
        binding.tvCoins.setText(String.valueOf(stats.getCoins()));
    }
}
