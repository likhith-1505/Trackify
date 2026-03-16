package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.databinding.DialogCelebrationBinding;

/**
 * CelebrationDialog - Full-screen badge unlock celebration
 * 
 * Features:
 * - Full-screen overlay with Lottie fireworks
 * - Glassmorphic card with badge details
 * - Scale + fade animations
 * - Appears globally over any screen
 * 
 * @author Trackify Team
 */
public class CelebrationDialog extends Dialog {

    private final DialogCelebrationBinding binding;
    private final Badge badge;

    public CelebrationDialog(Context context, Badge badge) {
        super(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        
        this.badge = badge;
        
        // Setup full-screen transparent dialog
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        
        // Inflate layout
        binding = DialogCelebrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Setup content
        setupViews();
        setupAnimations();
        setupListeners();
    }

    private void setupViews() {
        // Set badge data
        binding.tvBadgeIcon.setText(badge.getIcon());
        binding.tvBadgeName.setText(badge.getTitle());
        binding.tvBadgeDescription.setText(badge.getDescription());
    }

    private void setupAnimations() {
        // Animate card entrance with overshoot
        binding.cardCelebration.setScaleX(0f);
        binding.cardCelebration.setScaleY(0f);
        binding.cardCelebration.setAlpha(0f);
        
        binding.cardCelebration.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(500)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();
        
        // Animate badge icon with bounce
        binding.tvBadgeIcon.postDelayed(() -> {
            binding.tvBadgeIcon.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        binding.tvBadgeIcon.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(300)
                                .start();
                    })
                    .start();
        }, 300);
    }

    private void setupListeners() {
        // Dismiss on button click
        binding.btnAwesome.setOnClickListener(v -> {
            animateExit();
        });
    }

    private void animateExit() {
        binding.cardCelebration.animate()
                .scaleX(0.8f)
                .scaleY(0.8f)
                .alpha(0f)
                .setDuration(300)
                .withEndAction(this::dismiss)
                .start();
    }

    @Override
    public void show() {
        super.show();
        
        // Start Lottie animation
        binding.lottieFireworks.playAnimation();
    }
}
