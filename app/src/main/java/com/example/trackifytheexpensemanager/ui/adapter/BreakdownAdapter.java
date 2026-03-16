package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.data.model.CashDenomination;
import com.example.trackifytheexpensemanager.databinding.ItemBreakdownNoteBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * BreakdownAdapter - Adapter for Breakdown Mode showing note distribution
 */
public class BreakdownAdapter extends RecyclerView.Adapter<BreakdownAdapter.BreakdownViewHolder> {

    private List<CashDenomination> breakdown = new ArrayList<>();

    public void setBreakdown(List<CashDenomination> breakdown) {
        this.breakdown = breakdown;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BreakdownViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBreakdownNoteBinding binding = ItemBreakdownNoteBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new BreakdownViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BreakdownViewHolder holder, int position) {
        holder.bind(breakdown.get(position));
    }

    @Override
    public int getItemCount() {
        return breakdown.size();
    }

    static class BreakdownViewHolder extends RecyclerView.ViewHolder {
        private final ItemBreakdownNoteBinding binding;

        public BreakdownViewHolder(@NonNull ItemBreakdownNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CashDenomination denomination) {
            binding.tvBreakdownValue.setText(denomination.getDisplayValue());
            binding.tvBreakdownCount.setText("× " + denomination.getCount());

            // Set card color
            try {
                int color = Color.parseColor(denomination.getColor());
                binding.getRoot().setCardBackgroundColor(color);
            } catch (Exception e) {
                binding.getRoot().setCardBackgroundColor(Color.GRAY);
            }
        }
    }
}
