package com.example.trackifytheexpensemanager.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;

/**
 * IntroAdapter - ViewPager2 adapter for onboarding slides
 * 
 * Displays 4 tutorial slides:
 * 0. Overview - Master Your Money
 * 1. Automation - Zero Manual Entry
 * 2. Smart Scan - Snap & Save
 * 3. Team - Crafted by Engineers
 * 
 * @author Trackify Team
 */
public class IntroAdapter extends RecyclerView.Adapter<IntroAdapter.IntroViewHolder> {

    private final int[] layouts = {
        R.layout.slide_overview,
        R.layout.slide_automation,
        R.layout.slide_smart_scan,
        R.layout.slide_team
    };

    @NonNull
    @Override
    public IntroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(layouts[viewType], parent, false);
        return new IntroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IntroViewHolder holder, int position) {
        // No binding needed - layouts are static
    }

    @Override
    public int getItemCount() {
        return layouts.length;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    static class IntroViewHolder extends RecyclerView.ViewHolder {
        public IntroViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
