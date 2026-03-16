package com.example.trackifytheexpensemanager.ui.adapter;

import android.graphics.Color;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.data.model.CashDenomination;
import com.example.trackifytheexpensemanager.databinding.ItemCashNoteBinding;

import java.util.List;

/**
 * CashNoteAdapter - Adapter for Tally Mode cash counting
 */
public class CashNoteAdapter extends RecyclerView.Adapter<CashNoteAdapter.NoteViewHolder> {

    private final List<CashDenomination> denominations;
    private OnCountChangeListener listener;

    public interface OnCountChangeListener {
        void onCountChanged();
    }

    public CashNoteAdapter(List<CashDenomination> denominations) {
        this.denominations = denominations;
    }

    public void setOnCountChangeListener(OnCountChangeListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCashNoteBinding binding = ItemCashNoteBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new NoteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(denominations.get(position));
    }

    @Override
    public int getItemCount() {
        return denominations.size();
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {
        private final ItemCashNoteBinding binding;

        public NoteViewHolder(@NonNull ItemCashNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CashDenomination denomination) {
            // Set note value and color
            binding.tvNoteValue.setText(denomination.getDisplayValue());
            try {
                int color = Color.parseColor(denomination.getColor());
                binding.noteCard.setCardBackgroundColor(color);
            } catch (Exception e) {
                binding.noteCard.setCardBackgroundColor(Color.GRAY);
            }

            // Set count
            updateCount(denomination);

            // Plus button
            binding.btnPlus.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                denomination.increment();
                updateCount(denomination);
                if (listener != null) {
                    listener.onCountChanged();
                }
            });

            // Minus button
            binding.btnMinus.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                denomination.decrement();
                updateCount(denomination);
                if (listener != null) {
                    listener.onCountChanged();
                }
            });
        }

        private void updateCount(CashDenomination denomination) {
            binding.tvCount.setText(String.valueOf(denomination.getCount()));
            binding.tvSubtotal.setText("₹ " + formatNumber(denomination.getSubtotal()));
        }

        private String formatNumber(int amount) {
            return String.format("%,d", amount).replace(",", ",");
        }
    }
}
