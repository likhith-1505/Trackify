package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.Badge;
import com.example.trackifytheexpensemanager.databinding.ItemBadgeBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * BadgeAdapter - RecyclerView adapter for achievement badges
 * 
 * Features:
 * - Shows unlocked badges in full color with gold border
 * - Shows locked badges in grayscale with lock overlay
 * - Grid layout support (3 columns)
 * 
 * @author Trackify Team
 */
public class BadgeAdapter extends RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder> {

    private List<Badge> badges;
    private OnBadgeClickListener listener;

    public interface OnBadgeClickListener {
        void onBadgeClick(Badge badge);
    }

    public BadgeAdapter() {
        this.badges = new ArrayList<>();
    }

    public void setBadges(List<Badge> badges) {
        this.badges = badges;
        notifyDataSetChanged();
    }

    public void setOnBadgeClickListener(OnBadgeClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBadgeBinding binding = ItemBadgeBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new BadgeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
        Badge badge = badges.get(position);
        holder.bind(badge, listener);
    }

    @Override
    public int getItemCount() {
        return badges.size();
    }

    static class BadgeViewHolder extends RecyclerView.ViewHolder {
        private final ItemBadgeBinding binding;

        public BadgeViewHolder(ItemBadgeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Badge badge, OnBadgeClickListener listener) {
            // Set badge info
            binding.tvBadgeIcon.setText(badge.getIcon());
            binding.tvBadgeTitle.setText(badge.getTitle());
            binding.tvBadgeDescription.setText(badge.getDescription());

            if (badge.isUnlocked()) {
                // Unlocked: Full color + Gold border
                binding.cvBadgeBackground.setStrokeColor(
                    binding.getRoot().getContext().getColor(R.color.matte_gold)
                );
                binding.cvBadgeBackground.setStrokeWidth(4);
                binding.cvBadgeBackground.setCardElevation(8f);
                binding.cvLockOverlay.setVisibility(View.GONE);
                
                // Full color icon
                binding.tvBadgeIcon.setAlpha(1.0f);
                
            } else {
                // Locked: Grayscale + Lock overlay
                binding.cvBadgeBackground.setStrokeColor(
                    binding.getRoot().getContext().getColor(R.color.surface_variant)
                );
                binding.cvBadgeBackground.setStrokeWidth(2);
                binding.cvBadgeBackground.setCardElevation(0f);
                binding.cvBadgeBackground.setCardBackgroundColor(
                    binding.getRoot().getContext().getColor(R.color.surface_variant)
                );
                binding.cvLockOverlay.setVisibility(View.VISIBLE);
                
                // Grayscale effect on icon
                binding.tvBadgeIcon.setAlpha(0.3f);
            }

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                if (listener != null) {
                    listener.onBadgeClick(badge);
                }
            });
        }
    }
}
