package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.databinding.DialogBadgeUnlockBinding;

/**
 * BadgeUnlockDialog - Animated dialog for badge unlock celebration
 * 
 * Features:
 * - Badge icon with scale animation
 * - Gold theme with glassmorphism
 * - Haptic feedback
 * 
 * @author Trackify Team
 */
public class BadgeUnlockDialog extends DialogFragment {

    private static final String ARG_BADGE_ICON = "badge_icon";
    private static final String ARG_BADGE_NAME = "badge_name";
    private static final String ARG_BADGE_DESCRIPTION = "badge_description";

    private DialogBadgeUnlockBinding binding;

    public static BadgeUnlockDialog newInstance(Badge badge) {
        BadgeUnlockDialog dialog = new BadgeUnlockDialog();
        Bundle args = new Bundle();
        args.putString(ARG_BADGE_ICON, badge.getIcon());
        args.putString(ARG_BADGE_NAME, badge.getTitle());
        args.putString(ARG_BADGE_DESCRIPTION, badge.getDescription());
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        
        // Remove window background
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogBadgeUnlockBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Set badge info
        if (getArguments() != null) {
            binding.tvBadgeIcon.setText(getArguments().getString(ARG_BADGE_ICON));
            binding.tvBadgeName.setText(getArguments().getString(ARG_BADGE_NAME));
            binding.tvBadgeDescription.setText(getArguments().getString(ARG_BADGE_DESCRIPTION));
        }

        // Setup listeners
        binding.btnClose.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            dismiss();
        });

        // Animate badge icon
        animateBadgeIcon();
        
        // Haptic feedback
        binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    /**
     * Animate badge icon with scale bounce effect
     */
    private void animateBadgeIcon() {
        binding.tvBadgeIcon.setScaleX(0f);
        binding.tvBadgeIcon.setScaleY(0f);
        
        binding.tvBadgeIcon.animate()
            .scaleX(1.2f)
            .scaleY(1.2f)
            .setDuration(300)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .withEndAction(() -> {
                binding.tvBadgeIcon.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(200)
                    .start();
            })
            .start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
