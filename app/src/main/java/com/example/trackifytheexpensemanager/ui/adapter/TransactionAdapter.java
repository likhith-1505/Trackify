package com.example.trackifytheexpensemanager.ui.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;
import com.example.trackifytheexpensemanager.databinding.ItemTransactionBinding;
import com.example.trackifytheexpensemanager.utils.CategoryIconHelper;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * TransactionAdapter - RecyclerView adapter with DiffUtil for smooth animations
 * 
 * Features:
 * - DiffUtil for efficient list updates
 * - Dynamic category colors
 * - Formatted amounts with Indian Rupee
 * - Click listeners
 * 
 * @author Trackify Team
 */
public class TransactionAdapter extends ListAdapter<TransactionWithCategory, TransactionAdapter.TransactionViewHolder> {

    private final OnTransactionClickListener clickListener;
    private final NumberFormat currencyFormat;
    private final SimpleDateFormat dateFormat;

    public TransactionAdapter(OnTransactionClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        this.dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
    }

    private static final DiffUtil.ItemCallback<TransactionWithCategory> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<TransactionWithCategory>() {
            @Override
            public boolean areItemsTheSame(@NonNull TransactionWithCategory oldItem, 
                                          @NonNull TransactionWithCategory newItem) {
                return oldItem.getTransaction().getId() == newItem.getTransaction().getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull TransactionWithCategory oldItem, 
                                             @NonNull TransactionWithCategory newItem) {
                return oldItem.getTransaction().getAmount() == newItem.getTransaction().getAmount() &&
                       oldItem.getTransaction().getDate() == newItem.getTransaction().getDate() &&
                       oldItem.getCategoryName().equals(newItem.getCategoryName());
            }
        };

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false
        );
        return new TransactionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final ItemTransactionBinding binding;

        public TransactionViewHolder(@NonNull ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TransactionWithCategory item) {
            // Set title: Use note if available, otherwise use category name
            String note = item.getTransaction().getNote();
            String title;
            if (note != null && !note.isEmpty() && !"No note".equals(note)) {
                title = note;
            } else {
                title = item.getCategoryName();
            }
            binding.tvTitle.setText(title);

            // Set subtitle: Formatted date
            String dateStr = formatDate(item.getTransaction().getDate());
            binding.tvSubtitle.setText(dateStr);
            
            // Set payment mode
            String paymentMode = item.getTransaction().getPaymentMethod();
            if (paymentMode != null && !paymentMode.isEmpty()) {
                binding.tvPaymentMode.setText("• " + paymentMode);
                binding.tvPaymentMode.setVisibility(View.VISIBLE);
            } else {
                binding.tvPaymentMode.setVisibility(View.GONE);
            }

            // Set amount with color based on type
            double amount = item.getTransaction().getAmount();
            String type = item.getTransaction().getType();
            
            String amountText;
            int amountColor;
            
            if ("Income".equals(type)) {
                amountText = CurrencyUtils.formatWithSign(amount, true);
                amountColor = Color.parseColor("#00E676"); // income_green
            } else {
                amountText = CurrencyUtils.formatWithSign(amount, false);
                amountColor = Color.parseColor("#FF5252"); // expense_red
            }
            
            binding.tvAmount.setText(amountText);
            binding.tvAmount.setTextColor(amountColor);

            // Set category icon using CategoryIconHelper
            int iconRes = CategoryIconHelper.getIconResource(item.getCategoryName());
            binding.ivCategoryIcon.setImageResource(iconRes);
            
            // Set icon tint to white for visibility
            binding.ivCategoryIcon.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            
            // Set background circle color based on transaction type
            int backgroundColor;
            if ("Income".equals(type)) {
                backgroundColor = Color.parseColor("#00E676"); // income_green
            } else {
                backgroundColor = Color.parseColor("#FF5252"); // expense_red
            }
            binding.cvCategoryIcon.setCardBackgroundColor(backgroundColor);

            // Click listener
            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTransactionClick(item);
                }
            });
        }

        private String formatCurrency(double amount) {
            // Format as Indian Rupee without symbol (we'll add it manually)
            return String.format(Locale.getDefault(), "₹%.0f", amount);
        }

        private String formatDate(long timestamp) {
            Date date = new Date(timestamp);
            Date today = new Date();
            
            // Check if today
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            if (dayFormat.format(date).equals(dayFormat.format(today))) {
                return "Today";
            }
            
            // Check if yesterday
            Date yesterday = new Date(today.getTime() - 24 * 60 * 60 * 1000);
            if (dayFormat.format(date).equals(dayFormat.format(yesterday))) {
                return "Yesterday";
            }
            
            // Otherwise format as date
            return dateFormat.format(date);
        }
    }

    /**
     * Click listener interface
     */
    public interface OnTransactionClickListener {
        void onTransactionClick(TransactionWithCategory transaction);
    }
}
