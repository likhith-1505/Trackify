package com.example.trackifytheexpensemanager.base;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsetsController;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.viewbinding.ViewBinding;

/**
 * BaseActivity - Foundation for all activities in Trackify
 * 
 * Features:
 * - Transparent status bar for immersive UI
 * - ViewBinding support
 * - Consistent theme application
 * - Edge-to-edge display
 * 
 * @author Trackify Team
 */
public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity {

    protected VB binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize ViewBinding
        binding = getViewBinding();
        setContentView(binding.getRoot());
        
        // Setup immersive status bar AFTER setContentView
        setupTransparentStatusBar();
        
        // Initialize activity-specific components
        initializeViews();
        observeData();
        setupListeners();
    }

    /**
     * Configure transparent status bar with dark icons
     */
    private void setupTransparentStatusBar() {
        // Enable edge-to-edge display
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        // Make status bar transparent
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        
        // Set status bar icons to light mode (white icons on dark background)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                // Don't set light appearance - keep icons white for dark theme
                controller.setSystemBarsAppearance(0, 
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // For older APIs, clear the light status bar flag
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | 
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }
    }

    /**
     * Abstract method to provide ViewBinding instance
     * Must be implemented by child activities
     */
    protected abstract VB getViewBinding();

    /**
     * Initialize views and UI components
     * Override in child activities
     */
    protected void initializeViews() {
        // To be implemented by child activities
    }

    /**
     * Setup click listeners and user interactions
     * Override in child activities
     */
    protected void setupListeners() {
        // To be implemented by child activities
    }

    /**
     * Observe LiveData from ViewModels
     * Override in child activities
     */
    protected void observeData() {
        // To be implemented by child activities
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
