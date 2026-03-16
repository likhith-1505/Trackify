package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.ThemeSkin;
import com.example.trackifytheexpensemanager.databinding.ItemThemeSkinBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * ThemeSkinAdapter - ViewPager2 adapter for theme carousel
 * 
 * Features:
 * - Shows theme preview with colors
 * - Buy/Apply button logic
 * - Lock overlay for locked themes
 * 
 * @author Trackify Team
 */
public class ThemeSkinAdapter extends RecyclerView.Adapter<ThemeSkinAdapter.ThemeViewHolder> {

    private List<ThemeSkin> themes;
    private OnThemeActionListener listener;
    private String activeThemeId;

    public interface OnThemeActionListener {
        void onBuyTheme(ThemeSkin theme);
        void onApplyTheme(ThemeSkin theme);
    }

    public ThemeSkinAdapter() {
        this.themes = new ArrayList<>();
    }

    public void setThemes(List<ThemeSkin> themes) {
        this.themes = themes;
        notifyDataSetChanged();
    }

    public void setActiveThemeId(String themeId) {
        this.activeThemeId = themeId;
        notifyDataSetChanged();
    }

    public void setOnThemeActionListener(OnThemeActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ThemeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemThemeSkinBinding binding = ItemThemeSkinBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new ThemeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ThemeViewHolder holder, int position) {
        ThemeSkin theme = themes.get(position);
        holder.bind(theme, listener, activeThemeId);
    }

    @Override
    public int getItemCount() {
        return themes.size();
    }

    static class ThemeViewHolder extends RecyclerView.ViewHolder {
        private final ItemThemeSkinBinding binding;

        public ThemeViewHolder(ItemThemeSkinBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ThemeSkin theme, OnThemeActionListener listener, String activeThemeId) {
            // Set theme info
            binding.tvThemeName.setText(theme.getName());
            binding.tvThemeDescription.setText(theme.getDescription());

            // Apply theme colors to preview
            try {
                binding.flThemePreview.setBackgroundColor(Color.parseColor(theme.getBackgroundColor()));
                binding.cardPreview.setCardBackgroundColor(Color.parseColor(theme.getSurfaceColor()));
                binding.viewAccentPreview.setBackgroundColor(Color.parseColor(theme.getAccentColor()));
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Check if theme is active
            boolean isActive = theme.getId().equals(activeThemeId);

            if (theme.isUnlocked()) {
                // Theme is unlocked
                binding.flLockOverlay.setVisibility(View.GONE);
                
                if (isActive) {
                    // Currently active theme
                    binding.btnAction.setText("✓ ACTIVE");
                    binding.btnAction.setBackgroundTintList(
                        binding.getRoot().getContext().getColorStateList(R.color.success)
                    );
                    binding.btnAction.setIcon(null);
                    binding.btnAction.setEnabled(false);
                } else {
                    // Unlocked but not active
                    binding.btnAction.setText("APPLY");
                    binding.btnAction.setBackgroundTintList(
                        binding.getRoot().getContext().getColorStateList(R.color.matte_gold)
                    );
                    binding.btnAction.setIcon(null);
                    binding.btnAction.setEnabled(true);
                    
                    binding.btnAction.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        if (listener != null) {
                            listener.onApplyTheme(theme);
                        }
                    });
                }
            } else {
                // Theme is locked
                binding.flLockOverlay.setVisibility(View.GONE); // Remove overlay, just show button
                
                if (theme.getCoinCost() == 0) {
                    binding.btnAction.setText("FREE");
                } else {
                    binding.btnAction.setText("BUY - " + theme.getCoinCost() + " 🪙");
                }
                
                binding.btnAction.setBackgroundTintList(
                    binding.getRoot().getContext().getColorStateList(R.color.matte_gold)
                );
                binding.btnAction.setIcon(
                    binding.getRoot().getContext().getDrawable(R.drawable.ic_lock)
                );
                binding.btnAction.setEnabled(true);
                
                binding.btnAction.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (listener != null) {
                        listener.onBuyTheme(theme);
                    }
                });
            }
        }
    }
}
