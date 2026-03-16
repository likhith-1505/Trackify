package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.SheetAddMoneyBinding;
import com.example.trackifytheexpensemanager.ui.viewmodel.SavingsViewModel;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.snackbar.Snackbar;

/**
 * AddMoneySheet - Premium bottom sheet for depositing money to savings goals
 * 
 * Features:
 * - Quick amount chips (₹500, ₹1000, ₹5000, ₹10000)
 * - Large centered custom amount input
 * - Real-time validation
 * - Haptic feedback
 * 
 * @author Trackify Team
 */
public class AddMoneySheet extends BottomSheetDialogFragment {

    private static final String ARG_GOAL = "goal";
    
    private SheetAddMoneyBinding binding;
    private SavingsViewModel viewModel;
    private SavingGoal goal;
    private OnMoneyAddedListener listener;

    public interface OnMoneyAddedListener {
        void onMoneyAdded(double amount, boolean isCompleted);
    }

    public static AddMoneySheet newInstance(SavingGoal goal) {
        AddMoneySheet fragment = new AddMoneySheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GOAL, goal);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnMoneyAddedListener(OnMoneyAddedListener listener) {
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
        binding = SheetAddMoneyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(SavingsViewModel.class);

        // Get goal from arguments
        if (getArguments() != null) {
            goal = (SavingGoal) getArguments().getSerializable(ARG_GOAL);
        }

        if (goal == null) {
            dismiss();
            return;
        }

        // Set goal name
        binding.tvGoalName.setText("to " + goal.getName());

        // Setup listeners
        setupQuickAmountChips();
        setupDepositButton();
    }

    private void setupQuickAmountChips() {
        // ₹500 chip
        binding.chip500.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            addQuickAmount(500);
        });

        // ₹1000 chip
        binding.chip1000.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            addQuickAmount(1000);
        });

        // ₹5000 chip
        binding.chip5000.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            addQuickAmount(5000);
        });

        // ₹10000 chip
        binding.chip10000.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            addQuickAmount(10000);
        });
    }

    private void addQuickAmount(int amount) {
        String currentText = binding.etAmount.getText().toString();
        int currentAmount = 0;
        
        if (!TextUtils.isEmpty(currentText)) {
            try {
                currentAmount = Integer.parseInt(currentText);
            } catch (NumberFormatException e) {
                currentAmount = 0;
            }
        }
        
        int newAmount = currentAmount + amount;
        binding.etAmount.setText(String.valueOf(newAmount));
        binding.etAmount.setSelection(binding.etAmount.getText().length());
    }

    private void setupDepositButton() {
        binding.btnDeposit.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            
            String amountStr = binding.etAmount.getText().toString().trim();
            
            if (TextUtils.isEmpty(amountStr)) {
                Snackbar.make(binding.getRoot(), 
                    "Please enter an amount", 
                    Snackbar.LENGTH_SHORT).show();
                return;
            }
            
            try {
                double amount = Double.parseDouble(amountStr);
                
                if (amount <= 0) {
                    Snackbar.make(binding.getRoot(), 
                        "Amount must be greater than 0", 
                        Snackbar.LENGTH_SHORT).show();
                    return;
                }
                
                depositMoney(amount);
                
            } catch (NumberFormatException e) {
                Snackbar.make(binding.getRoot(), 
                    "Invalid amount", 
                    Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void depositMoney(double amount) {
        // Update in database
        viewModel.addMoney(goal.getId(), amount);
        
        // Update local goal object
        goal.setSavedAmount(goal.getSavedAmount() + amount);
        
        // Check if goal is completed
        boolean isCompleted = goal.isCompleted();
        
        // Notify listener
        if (listener != null) {
            listener.onMoneyAdded(amount, isCompleted);
        }
        
        // Show success message
        String message = isCompleted 
            ? "🎉 Congratulations! Goal completed!" 
            : "✅ Deposited " + CurrencyUtils.formatWithoutDecimals(amount);
        
        if (getParentFragment() != null) {
            View parentView = getParentFragment().getView();
            if (parentView != null) {
                Snackbar.make(parentView, message, Snackbar.LENGTH_SHORT).show();
            }
        }
        
        // Dismiss sheet
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
