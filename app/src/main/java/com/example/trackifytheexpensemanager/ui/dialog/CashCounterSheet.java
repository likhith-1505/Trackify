package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.CashDenomination;
import com.example.trackifytheexpensemanager.databinding.PageBreakdownModeBinding;
import com.example.trackifytheexpensemanager.databinding.PageTallyModeBinding;
import com.example.trackifytheexpensemanager.databinding.SheetCashCalculatorBinding;
import com.example.trackifytheexpensemanager.ui.adapter.BreakdownAdapter;
import com.example.trackifytheexpensemanager.ui.adapter.CashNoteAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * CashCounterSheet - Premium cash denomination calculator
 * 
 * Features:
 * - Tally Mode: Manual counting with steppers
 * - Breakdown Mode: Automatic note distribution
 * - Color-coded currency notes
 * - Haptic feedback on all interactions
 */
public class CashCounterSheet extends BottomSheetDialogFragment {

    private SheetCashCalculatorBinding binding;
    private List<CashDenomination> denominations;
    private CashNoteAdapter tallyAdapter;
    private BreakdownAdapter breakdownAdapter;
    
    private PageTallyModeBinding tallyBinding;
    private PageBreakdownModeBinding breakdownBinding;
    
    private OnAmountSelectedListener listener;

    public interface OnAmountSelectedListener {
        void onAmountSelected(double amount);
    }

    public static CashCounterSheet newInstance() {
        return new CashCounterSheet();
    }

    public void setOnAmountSelectedListener(OnAmountSelectedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new BottomSheetDialog(requireContext(), getTheme());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetCashCalculatorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeDenominations();
        setupViewPager();
        setupTabs();
        setupBottomCard();
    }

    private void initializeDenominations() {
        denominations = new ArrayList<>();
        // Indian currency notes and coins with realistic colors
        denominations.add(new CashDenomination(2000, "#E0E0E0")); // Grey (if needed)
        denominations.add(new CashDenomination(500, "#808080"));  // Stone Grey
        denominations.add(new CashDenomination(200, "#FF5722"));  // Bright Orange
        denominations.add(new CashDenomination(100, "#9C27B0"));  // Lavender
        denominations.add(new CashDenomination(50, "#00BCD4"));   // Cyan
        denominations.add(new CashDenomination(20, "#CDDC39"));   // Green Yellow
        denominations.add(new CashDenomination(10, "#795548"));   // Chocolate Brown
        denominations.add(new CashDenomination(5, "#4CAF50"));    // Green
        denominations.add(new CashDenomination(2, "#9E9E9E"));    // Grey Coin
        denominations.add(new CashDenomination(1, "#FFB74D"));    // Gold Coin
    }

    private void setupViewPager() {
        // Create Tally Mode view
        tallyBinding = PageTallyModeBinding.inflate(getLayoutInflater());
        tallyAdapter = new CashNoteAdapter(denominations);
        tallyAdapter.setOnCountChangeListener(this::updateGrandTotal);
        tallyBinding.rvDenominations.setLayoutManager(new LinearLayoutManager(requireContext()));
        tallyBinding.rvDenominations.setAdapter(tallyAdapter);

        // Create Breakdown Mode view
        breakdownBinding = PageBreakdownModeBinding.inflate(getLayoutInflater());
        breakdownAdapter = new BreakdownAdapter();
        breakdownBinding.rvBreakdown.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        breakdownBinding.rvBreakdown.setAdapter(breakdownAdapter);

        // Setup breakdown input listener
        breakdownBinding.etBreakdownAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    try {
                        int amount = Integer.parseInt(s.toString());
                        calculateBreakdown(amount);
                    } catch (NumberFormatException e) {
                        // Ignore invalid input
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Show Tally Mode by default
        showTallyMode();
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    showTallyMode();
                } else {
                    showBreakdownMode();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void showTallyMode() {
        binding.viewPager.removeAllViews();
        
        // Set proper layout params for match_parent
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        tallyBinding.getRoot().setLayoutParams(params);
        binding.viewPager.addView(tallyBinding.getRoot());
        
        // Notify adapter after view is attached
        tallyBinding.rvDenominations.post(() -> {
            if (tallyAdapter != null) {
                tallyAdapter.notifyDataSetChanged();
            }
        });
        
        // Animate transition
        tallyBinding.getRoot().setAlpha(0f);
        tallyBinding.getRoot().animate()
            .alpha(1f)
            .setDuration(200)
            .start();
            
        updateGrandTotal();
    }

    private void showBreakdownMode() {
        binding.viewPager.removeAllViews();
        
        // Set proper layout params for match_parent
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        );
        breakdownBinding.getRoot().setLayoutParams(params);
        binding.viewPager.addView(breakdownBinding.getRoot());
        
        // Notify adapter after view is attached
        breakdownBinding.rvBreakdown.post(() -> {
            if (breakdownAdapter != null) {
                breakdownAdapter.notifyDataSetChanged();
            }
        });
        
        // Animate transition
        breakdownBinding.getRoot().setAlpha(0f);
        breakdownBinding.getRoot().animate()
            .alpha(1f)
            .setDuration(200)
            .start();
            
        updateGrandTotalFromBreakdown();
    }

    private void setupBottomCard() {
        binding.btnUseAmount.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
            
            if (listener != null) {
                String totalText = binding.tvGrandTotal.getText().toString();
                try {
                    // Remove ₹ and spaces, parse amount
                    String amountStr = totalText.replace("₹", "").replace(",", "").trim();
                    double amount = Double.parseDouble(amountStr);
                    listener.onAmountSelected(amount);
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }
            
            dismiss();
        });
    }

    private void updateGrandTotal() {
        int total = 0;
        for (CashDenomination denomination : denominations) {
            total += denomination.getSubtotal();
        }
        binding.tvGrandTotal.setText("₹ " + formatNumber(total));
    }

    private void updateGrandTotalFromBreakdown() {
        String amountText = breakdownBinding.etBreakdownAmount.getText().toString();
        if (!amountText.isEmpty()) {
            try {
                int amount = Integer.parseInt(amountText);
                binding.tvGrandTotal.setText("₹ " + formatNumber(amount));
            } catch (NumberFormatException e) {
                binding.tvGrandTotal.setText("₹ 0");
            }
        } else {
            binding.tvGrandTotal.setText("₹ 0");
        }
    }

    private void calculateBreakdown(int amount) {
        List<CashDenomination> breakdown = new ArrayList<>();
        int remaining = amount;

        // Calculate breakdown from highest to lowest denomination
        for (CashDenomination denomination : denominations) {
            int count = remaining / denomination.getValue();
            if (count > 0) {
                CashDenomination breakdownItem = new CashDenomination(
                    denomination.getValue(), denomination.getColor());
                breakdownItem.setCount(count);
                breakdown.add(breakdownItem);
                remaining -= count * denomination.getValue();
            }
        }

        // Update adapter
        breakdownAdapter.setBreakdown(breakdown);
        
        // Show with animation if we have breakdown
        if (!breakdown.isEmpty()) {
            if (breakdownBinding.rvBreakdown.getVisibility() != View.VISIBLE) {
                breakdownBinding.rvBreakdown.setVisibility(View.VISIBLE);
                breakdownBinding.rvBreakdown.setAlpha(0f);
                breakdownBinding.rvBreakdown.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start();
            } else {
                breakdownBinding.rvBreakdown.setAlpha(1f);
            }
        } else {
            breakdownBinding.rvBreakdown.setVisibility(View.GONE);
        }

        updateGrandTotalFromBreakdown();
    }

    private String formatNumber(int amount) {
        return String.format("%,d", amount).replace(",", ",");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
