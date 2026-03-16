package com.example.trackifytheexpensemanager.ui.fragment;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.ThemeSkin;
import com.example.trackifytheexpensemanager.data.model.UserGameStats;
import com.example.trackifytheexpensemanager.databinding.FragmentShopBinding;
import com.example.trackifytheexpensemanager.ui.adapter.ThemeSkinAdapter;
import com.example.trackifytheexpensemanager.ui.gamification.GamificationViewModel;
import com.example.trackifytheexpensemanager.utils.GamificationManager;
import com.example.trackifytheexpensemanager.utils.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * ShopFragment - Theme shop where users spend coins to unlock skins
 * 
 * Features:
 * - Carousel of themes
 * - Purchase with coins
 * - Apply themes instantly
 * - Page indicators
 * 
 * @author Trackify Team
 */
public class ShopFragment extends Fragment {

    private FragmentShopBinding binding;
    private GamificationViewModel viewModel;
    private ThemeSkinAdapter adapter;
    private ThemeHelper themeHelper;
    private UserGameStats currentStats;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentShopBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize
        viewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        themeHelper = new ThemeHelper(requireContext());
        adapter = new ThemeSkinAdapter();

        // Setup ViewPager
        setupThemeCarousel();

        // Observe data
        observeGameStats();
    }

    private void setupThemeCarousel() {
        // Load themes
        List<ThemeSkin> themes = themeHelper.getAllThemes();
        adapter.setThemes(themes);
        adapter.setActiveThemeId(themeHelper.getActiveThemeId());

        // Setup ViewPager2
        binding.vpThemes.setAdapter(adapter);
        binding.vpThemes.setOffscreenPageLimit(1);

        // Add page transformer for smooth animation
        binding.vpThemes.setPageTransformer((page, position) -> {
            float absPos = Math.abs(position);
            page.setScaleY(1f - (absPos * 0.1f));
            page.setAlpha(1f - (absPos * 0.3f));
        });

        // Setup page indicators
        setupPageIndicators(themes.size());

        // Listen for page changes
        binding.vpThemes.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updatePageIndicator(position);
            }
        });

        // Setup listeners
        adapter.setOnThemeActionListener(new ThemeSkinAdapter.OnThemeActionListener() {
            @Override
            public void onBuyTheme(ThemeSkin theme) {
                purchaseTheme(theme);
            }

            @Override
            public void onApplyTheme(ThemeSkin theme) {
                applyTheme(theme);
            }
        });
    }

    private void setupPageIndicators(int count) {
        binding.llIndicator.removeAllViews();
        
        for (int i = 0; i < count; i++) {
            View indicator = new View(requireContext());
            int size = (int) (8 * getResources().getDisplayMetrics().density);
            int margin = (int) (4 * getResources().getDisplayMetrics().density);
            
            ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(size, size);
            params.setMargins(margin, 0, margin, 0);
            indicator.setLayoutParams(params);
            indicator.setBackgroundResource(R.drawable.bg_page_indicator);
            indicator.setAlpha(i == 0 ? 1.0f : 0.3f);
            
            binding.llIndicator.addView(indicator);
        }
    }

    private void updatePageIndicator(int position) {
        for (int i = 0; i < binding.llIndicator.getChildCount(); i++) {
            View indicator = binding.llIndicator.getChildAt(i);
            indicator.setAlpha(i == position ? 1.0f : 0.3f);
            
            if (i == position) {
                ObjectAnimator.ofFloat(indicator, "scaleX", 1.0f, 1.2f, 1.0f).setDuration(300).start();
                ObjectAnimator.ofFloat(indicator, "scaleY", 1.0f, 1.2f, 1.0f).setDuration(300).start();
            }
        }
    }

    private void observeGameStats() {
        viewModel.getGameStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                currentStats = stats;
                binding.tvCoinBalance.setText(String.valueOf(stats.getCoins()));
            }
        });
    }

    private void purchaseTheme(ThemeSkin theme) {
        if (currentStats == null) {
            Toast.makeText(requireContext(), "Loading stats...", Toast.LENGTH_SHORT).show();
            return;
        }

        int userCoins = currentStats.getCoins();
        int cost = theme.getCoinCost();

        if (userCoins >= cost) {
            // Show confirmation dialog
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Purchase Theme")
                .setMessage("Buy \"" + theme.getName() + "\" for " + cost + " coins?")
                .setPositiveButton("Buy", (dialog, which) -> {
                    // Deduct coins
                    GamificationManager gamificationManager = GamificationManager.getInstance(requireContext());
                    gamificationManager.addCoins(-cost);

                    // Unlock theme
                    themeHelper.unlockTheme(theme.getId());
                    theme.setUnlocked(true);

                    // Update adapter
                    adapter.notifyDataSetChanged();

                    // Show success animation
                    showSuccessAnimation();

                    // Haptic feedback
                    binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);

                    Toast.makeText(requireContext(),
                        "🎉 " + theme.getName() + " unlocked!",
                        Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        } else {
            // Not enough coins
            int needed = cost - userCoins;
            Toast.makeText(requireContext(),
                "❌ Not enough coins! Need " + needed + " more 🪙",
                Toast.LENGTH_LONG).show();
            
            // Shake animation
            binding.tvCoinBalance.animate()
                .translationX(-10f)
                .setDuration(50)
                .withEndAction(() -> {
                    binding.tvCoinBalance.animate()
                        .translationX(10f)
                        .setDuration(50)
                        .withEndAction(() -> {
                            binding.tvCoinBalance.animate()
                                .translationX(0f)
                                .setDuration(50)
                                .start();
                        })
                        .start();
                })
                .start();
        }
    }

    private void applyTheme(ThemeSkin theme) {
        // Save as active theme
        themeHelper.setActiveTheme(theme.getId());
        
        // Update adapter
        adapter.setActiveThemeId(theme.getId());
        adapter.notifyDataSetChanged();
        
        // Apply theme to MainActivity
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            themeHelper.applyTheme(mainActivity.getBinding().getRoot());
        }
        
        // Haptic feedback
        binding.getRoot().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        
        Toast.makeText(requireContext(),
            "✓ " + theme.getName() + " applied!",
            Toast.LENGTH_SHORT).show();
    }

    private void showSuccessAnimation() {
        // Animate coin balance
        binding.tvCoinBalance.animate()
            .scaleX(1.3f)
            .scaleY(1.3f)
            .setDuration(200)
            .withEndAction(() -> {
                binding.tvCoinBalance.animate()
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
