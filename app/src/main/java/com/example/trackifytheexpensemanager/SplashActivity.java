package com.example.trackifytheexpensemanager;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trackifytheexpensemanager.databinding.ActivitySplashBinding;
import com.example.trackifytheexpensemanager.utils.PrefManager;

/**
 * SplashActivity - Premium Entry Point
 * 
 * Features:
 * - Elegant fade-in animation for logo and text
 * - First launch detection
 * - Smooth transition to IntroActivity or MainActivity
 * 
 * @author Trackify Team
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2500; // 2.5 seconds
    private static final long ANIMATION_DURATION = 1000; // 1 second

    private ActivitySplashBinding binding;
    private PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize PrefManager
        prefManager = new PrefManager(this);

        // Start fade-in animation
        startAnimation();

        // Navigate after delay
        new Handler().postDelayed(this::navigateToNextScreen, SPLASH_DELAY);
    }

    /**
     * Animate logo and text with fade-in effect
     */
    private void startAnimation() {
        // Create fade-in animators
        ObjectAnimator iconFade = ObjectAnimator.ofFloat(binding.ivAppIcon, View.ALPHA, 0f, 1f);
        ObjectAnimator nameFade = ObjectAnimator.ofFloat(binding.tvAppName, View.ALPHA, 0f, 1f);
        ObjectAnimator creditFade = ObjectAnimator.ofFloat(binding.tvCredit, View.ALPHA, 0f, 1f);

        // Set duration
        iconFade.setDuration(ANIMATION_DURATION);
        nameFade.setDuration(ANIMATION_DURATION);
        creditFade.setDuration(ANIMATION_DURATION);

        // Set interpolator for smooth animation
        AccelerateDecelerateInterpolator interpolator = new AccelerateDecelerateInterpolator();
        iconFade.setInterpolator(interpolator);
        nameFade.setInterpolator(interpolator);
        creditFade.setInterpolator(interpolator);

        // Play animations together
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(iconFade, nameFade, creditFade);
        animatorSet.start();
    }

    /**
     * Navigate to appropriate screen based on first launch status
     */
    private void navigateToNextScreen() {
        Intent intent;

        if (prefManager.isFirstTimeLaunch()) {
            // First time - show intro
            intent = new Intent(SplashActivity.this, IntroActivity.class);
        } else {
            // Not first time - go to main app
            intent = new Intent(SplashActivity.this, MainActivity.class);
        }

        startActivity(intent);
        finish(); // Prevent back navigation to splash
        
        // Add smooth transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
