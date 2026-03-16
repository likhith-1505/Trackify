package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.databinding.DialogLevelUpBinding;

/**
 * LevelUpDialog - Epic video game-style level up celebration
 * 
 * Features:
 * - Fireworks Lottie animation background
 * - Dramatic text animations
 * - Sound effect playback
 * - Coin reward display
 * 
 * @author Trackify Team
 */
public class LevelUpDialog extends DialogFragment {

    private static final String ARG_NEW_LEVEL = "new_level";
    private static final String ARG_BONUS_COINS = "bonus_coins";

    private DialogLevelUpBinding binding;
    private MediaPlayer mediaPlayer;

    public static LevelUpDialog newInstance(int newLevel, int bonusCoins) {
        LevelUpDialog dialog = new LevelUpDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_NEW_LEVEL, newLevel);
        args.putInt(ARG_BONUS_COINS, bonusCoins);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        
        // Make dialog fullscreen with transparent background
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        
        // Non-cancelable - user must click button
        setCancelable(false);
        
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogLevelUpBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get arguments
        int newLevel = 1;
        int bonusCoins = 100;
        
        if (getArguments() != null) {
            newLevel = getArguments().getInt(ARG_NEW_LEVEL, 1);
            bonusCoins = getArguments().getInt(ARG_BONUS_COINS, 100);
        }

        // Set text
        binding.tvNewLevel.setText("You are now Level " + newLevel);
        binding.tvBonusCoins.setText("+" + bonusCoins + " Coins");

        // Play sound effect
        playSoundEffect();

        // Start animations
        animateLevelUp();

        // Setup button
        binding.btnAwesome.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            dismiss();
        });

        // Haptic feedback
        binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    /**
     * Play level up sound effect
     */
    private void playSoundEffect() {
        try {
            // TODO: Add level_up.mp3 to res/raw/ directory
            // mediaPlayer = MediaPlayer.create(requireContext(), R.raw.level_up);
            // For now, skip sound effect until audio file is added
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    mediaPlayer = null;
                });
                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Silently fail if sound file not found
        }
    }

    /**
     * Animate dialog elements with dramatic effects
     */
    private void animateLevelUp() {
        // Initial state - hidden
        binding.tvLevelUp.setAlpha(0f);
        binding.tvLevelUp.setScaleX(0.3f);
        binding.tvLevelUp.setScaleY(0.3f);
        
        binding.tvNewLevel.setAlpha(0f);
        binding.tvNewLevel.setTranslationY(50f);
        
        // Animate "LEVEL UP!" text - Explosive entrance
        binding.tvLevelUp.animate()
            .alpha(1f)
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(500)
            .setInterpolator(new OvershootInterpolator())
            .withEndAction(() -> {
                // Pulse animation
                binding.tvLevelUp.animate()
                    .scaleX(1.1f)
                    .scaleY(1.1f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        binding.tvLevelUp.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(300)
                            .start();
                    })
                    .start();
            })
            .start();

        // Animate level text - Slide up
        binding.tvNewLevel.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(300)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .start();

        // Animate button - Scale in
        binding.btnAwesome.setScaleX(0f);
        binding.btnAwesome.setScaleY(0f);
        binding.btnAwesome.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(400)
            .setStartDelay(800)
            .setInterpolator(new OvershootInterpolator())
            .start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        
        // Release media player
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        
        binding = null;
    }
}
