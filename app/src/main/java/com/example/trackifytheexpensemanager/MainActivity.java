package com.example.trackifytheexpensemanager;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.base.BaseActivity;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;
import com.example.trackifytheexpensemanager.databinding.ActivityMainBinding;
import com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog;
import com.example.trackifytheexpensemanager.ui.dialog.CelebrationDialog;
import com.example.trackifytheexpensemanager.ui.dialog.LevelUpDialog;
import com.example.trackifytheexpensemanager.ui.fragment.SavingsFragment;
import com.example.trackifytheexpensemanager.ui.gamification.GamificationViewModel;
import com.example.trackifytheexpensemanager.ui.home.HomeFragment;
import com.example.trackifytheexpensemanager.ui.stats.StatsFragment;
import com.example.trackifytheexpensemanager.utils.GamificationManager;
import com.example.trackifytheexpensemanager.utils.ThemeHelper;
import com.example.trackifytheexpensemanager.utils.WorkManagerHelper;
import com.google.android.material.snackbar.Snackbar;

/**
 * MainActivity - Entry point for Trackify
 * 
 * Premium Expense Manager with Neo-Glassmorphism UI
 * 
 * @author Trackify Team
 */
public class MainActivity extends BaseActivity<ActivityMainBinding> {

    private static final int SMS_PERMISSION_CODE = 101;
    private static final int NOTIFICATION_PERMISSION_CODE = 102;
    private GamificationViewModel gamificationViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force dark mode for consistent theme
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected ActivityMainBinding getViewBinding() {
        return ActivityMainBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initializeViews() {
        super.initializeViews();
        
        // Setup ViewModel
        gamificationViewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        
        // Apply saved theme
        ThemeHelper themeHelper = new ThemeHelper(this);
        themeHelper.applyTheme(binding.getRoot());
        
        // Initialize gamification system and update streak
        GamificationManager gamificationManager = GamificationManager.getInstance(this);
        gamificationManager.updateStreak();
        
        // Setup level-up listener
        gamificationManager.setOnLevelUpListener(this::onLevelUp);
        
        // Setup global badge unlock observer
        setupBadgeUnlockObserver(gamificationManager);
        
        // Request SMS permissions for auto-transaction detection
        requestSmsPermissions();
        
        // Load HomeFragment by default
        loadFragment(new HomeFragment());
        
        // Schedule recurring bill checker (runs every 24 hours)
        WorkManagerHelper.scheduleRecurringBillChecker(this);
    }
    
    /**
     * Setup observer for global badge unlock events
     * Shows celebration dialog over any screen when badge is unlocked
     */
    private void setupBadgeUnlockObserver(GamificationManager gamificationManager) {
        gamificationManager.getUnlockedBadgeEvent().observe(this, badge -> {
            if (badge != null) {
                showCelebrationDialog(badge);
                // Reset event so it doesn't show again on rotate
                gamificationManager.getUnlockedBadgeEvent().setValue(null);
            }
        });
    }
    
    /**
     * Show full-screen celebration dialog for badge unlock
     */
    private void showCelebrationDialog(Badge badge) {
        CelebrationDialog dialog = new CelebrationDialog(this, badge);
        dialog.show();
    }

    @Override
    protected void setupListeners() {
        super.setupListeners();
        
        // Bottom Navigation
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            // Haptic feedback on navigation
            binding.bottomNavigation.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            
            if (itemId == R.id.navigation_home) {
                selectedFragment = new HomeFragment();
                binding.fabAddTransaction.show(); // Show FAB on Home
            } else if (itemId == R.id.navigation_stats) {
                selectedFragment = new StatsFragment();
                binding.fabAddTransaction.show(); // Show FAB on Stats
            } else if (itemId == R.id.navigation_savings) {
                selectedFragment = new SavingsFragment();
                binding.fabAddTransaction.hide(); // Hide FAB on Savings (has its own FAB)
            } else if (itemId == R.id.navigation_categories) {
                selectedFragment = new CategoriesFragment();
                binding.fabAddTransaction.show(); // Show FAB on Categories
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
                binding.fabAddTransaction.hide(); // Hide FAB on Settings
            }
            
            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
        
        // FAB Click
        binding.fabAddTransaction.setOnClickListener(v -> {
            // Haptic feedback
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            AddTransactionDialog dialog = new AddTransactionDialog();
            dialog.show(getSupportFragmentManager(), "AddTransactionDialog");
        });
    }

    /**
     * Handle level-up event
     */
    private void onLevelUp(int newLevel, int coinsAwarded) {
        runOnUiThread(() -> {
            // Show epic level-up dialog
            LevelUpDialog levelUpDialog = LevelUpDialog.newInstance(newLevel, coinsAwarded);
            levelUpDialog.show(getSupportFragmentManager(), "LevelUpDialog");
            
            // Haptic feedback
            binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        });
    }
    
    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit();
    }
    
    /**
     * Navigate to Stats fragment from HomeFragment
     */
    public void navigateToStats() {
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_stats);
    }

    /**
     * Get binding for theme application
     */
    public ActivityMainBinding getBinding() {
        return binding;
    }

    /**
     * Request SMS permissions for auto-transaction detection
     */
    private void requestSmsPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Check SMS permissions
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) 
                    != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) 
                    != PackageManager.PERMISSION_GRANTED) {
                
                ActivityCompat.requestPermissions(this,
                    new String[] {
                        Manifest.permission.RECEIVE_SMS,
                        Manifest.permission.READ_SMS
                    },
                    SMS_PERMISSION_CODE);
            }

            // Check notification permission (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                        new String[] { Manifest.permission.POST_NOTIFICATIONS },
                        NOTIFICATION_PERMISSION_CODE);
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS permission granted. Bank transactions will be auto-detected.", 
                    Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "SMS permission denied. Enable it in Settings for auto-transaction detection.", 
                    Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
