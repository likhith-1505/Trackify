package com.example.trackifytheexpensemanager;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trackifytheexpensemanager.databinding.ActivityAboutBinding;

/**
 * AboutActivity - Premium About & Credits Screen
 * 
 * Features:
 * - Neo-Glass design aesthetic
 * - Fade-in animation for logo
 * - Slide-up animation for credits card
 * - Team credits and app information
 * 
 * @author Trackify Team
 */
public class AboutActivity extends AppCompatActivity {

    private static final long LOGO_FADE_DURATION = 800;
    private static final long CARD_SLIDE_DURATION = 600;
    private static final long ANIMATION_DELAY = 200;

    private ActivityAboutBinding binding;
    
    // Easter Egg Variables
    private int tapCount = 0;
    private final Handler handler = new Handler();
    private final Runnable resetTapCount = () -> tapCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupListeners();
        startAnimations();
    }

    /**
     * Setup click listeners for footer actions
     */
    private void setupListeners() {
        binding.tvPrivacy.setOnClickListener(v -> {
            // TODO: Open Privacy Policy
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show();
        });

        binding.tvTerms.setOnClickListener(v -> {
            // TODO: Open Terms of Service
            Toast.makeText(this, "Terms of Service", Toast.LENGTH_SHORT).show();
        });
        
        // Easter Egg: Hidden Developer Terminal
        binding.cardVersion.setOnClickListener(v -> {
            // Increment tap count
            tapCount++;
            
            // Remove any pending reset callbacks
            handler.removeCallbacks(resetTapCount);
            
            // Schedule reset after 2 seconds of inactivity
            handler.postDelayed(resetTapCount, 2000);
            
            // Haptic feedback on every tap
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            
            // Breadcrumb messages
            if (tapCount == 4) {
                Toast.makeText(this, "System Locked 🔒", Toast.LENGTH_SHORT).show();
            } else if (tapCount == 5) {
                Toast.makeText(this, "Decrypting...", Toast.LENGTH_SHORT).show();
            } else if (tapCount == 7) {
                // Long press haptic for unlock
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                
                // Show the terminal
                showTerminalDialog();
                
                // Reset counter
                tapCount = 0;
                handler.removeCallbacks(resetTapCount);
            }
        });
    }

    /**
     * Start elegant animations for UI elements
     */
    private void startAnimations() {
        // Logo fade-in animation
        ObjectAnimator logoFade = ObjectAnimator.ofFloat(binding.ivLogo, View.ALPHA, 0f, 1f);
        logoFade.setDuration(LOGO_FADE_DURATION);
        logoFade.setInterpolator(new DecelerateInterpolator());

        // Credits card slide-up animation
        ObjectAnimator cardSlide = ObjectAnimator.ofFloat(
            binding.cardCredits, 
            View.TRANSLATION_Y, 
            100f, 
            0f
        );
        cardSlide.setDuration(CARD_SLIDE_DURATION);
        cardSlide.setInterpolator(new DecelerateInterpolator());
        cardSlide.setStartDelay(ANIMATION_DELAY);

        // Fade-in for credits card
        ObjectAnimator cardFade = ObjectAnimator.ofFloat(binding.cardCredits, View.ALPHA, 0f, 1f);
        cardFade.setDuration(CARD_SLIDE_DURATION);
        cardFade.setStartDelay(ANIMATION_DELAY);

        // Play animations together
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(logoFade, cardSlide, cardFade);
        animatorSet.start();
    }

    /**
     * Show hidden developer terminal (Easter Egg)
     */
    private void showTerminalDialog() {
        // Create terminal TextView
        TextView terminalView = new TextView(this);
        
        // Convert dp to pixels
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        terminalView.setPadding(padding, padding, padding, padding);
        
        // Terminal styling
        terminalView.setBackgroundColor(Color.BLACK);
        terminalView.setTextColor(Color.parseColor("#00FF00")); // Neon green
        terminalView.setTypeface(Typeface.MONOSPACE);
        terminalView.setTextSize(14);
        
        // Terminal text content
        String terminalText = 
            "> CONNECTING TO SERVER... [OK]\n" +
            "> BYPASSING FIREWALL... [OK]\n" +
            "\n" +
            "> ROOT USER DETECTED:\n" +
            "  Likhith Kumar B [Lead Architect]\n" +
            "\n" +
            "> SQUADRON MEMBERS:\n" +
            "  Ravi [Engineer]\n" +
            "  Vighnesh [Engineer]\n" +
            "  Abhinav [Engineer]\n" +
            "\n" +
            "> SYSTEM STATUS:\n" +
            "  Trackify Core: ONLINE\n" +
            "  Security: MAX\n" +
            "\n" +
            "> END OF LINE_";
        
        terminalView.setText(terminalText);
        
        // Build dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(terminalView)
            .setCancelable(true)
            .create();
        
        // Show dialog
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(resetTapCount);
        binding = null;
    }
}
