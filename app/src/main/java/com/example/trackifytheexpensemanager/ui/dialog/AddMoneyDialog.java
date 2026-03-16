package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.DialogAddMoneyBinding;
import com.example.trackifytheexpensemanager.ui.viewmodel.SavingsViewModel;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;
import com.example.trackifytheexpensemanager.utils.KeyboardUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * AddMoneyDialog - Bottom sheet dialog for adding money to savings goals
 * 
 * Features:
 * - Quick amount buttons (₹100, ₹500, ₹1000, ₹5000)
 * - Custom amount input
 * - Goal info display (current/target)
 * - Haptic feedback on interactions
 * - Automatic keyboard management
 * 
 * @author Trackify Team
 */
public class AddMoneyDialog extends BottomSheetDialogFragment {

    private static final String ARG_GOAL = "goal";
    
    private DialogAddMoneyBinding binding;
    private SavingsViewModel viewModel;
    private SavingGoal savingGoal;

    public static AddMoneyDialog newInstance(SavingGoal goal) {
        AddMoneyDialog dialog = new AddMoneyDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GOAL, goal);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            savingGoal = (SavingGoal) getArguments().getSerializable(ARG_GOAL);
        }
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
        binding = DialogAddMoneyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(SavingsViewModel.class);

        // Setup UI
        setupUI();
        setupClickListeners();
    }

    private void setupUI() {
        if (savingGoal == null) return;

        // Set goal info
        binding.tvGoalName.setText(savingGoal.getName());
        
        String savedText = CurrencyUtils.formatWithoutDecimals(savingGoal.getSavedAmount());
        String targetText = CurrencyUtils.formatWithoutDecimals(savingGoal.getTargetAmount());
        binding.tvCurrentAmount.setText(savedText + " / " + targetText);

        String remainingText = CurrencyUtils.formatWithoutDecimals(savingGoal.getRemainingAmount());
        binding.tvRemaining.setText(remainingText + " remaining");

        // Set progress
        int progress = savingGoal.getProgressPercentage();
        binding.progressBar.setProgress(progress);
    }

    private void setupClickListeners() {
        // Quick amount buttons
        binding.btn100.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            setAmount(100);
        });

        binding.btn500.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            setAmount(500);
        });

        binding.btn1000.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            setAmount(1000);
        });

        binding.btn5000.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            setAmount(5000);
        });

        // Add Money button
        binding.btnAddMoney.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            addMoney();
        });

        // Cancel button
        binding.btnCancel.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            KeyboardUtils.hideKeyboard(requireActivity());
            dismiss();
        });
    }

    private void setAmount(double amount) {
        binding.etAmount.setText(String.valueOf((int) amount));
        binding.etAmount.setSelection(binding.etAmount.getText().length());
    }

    private void addMoney() {
        String amountStr = binding.etAmount.getText().toString().trim();
        
        if (TextUtils.isEmpty(amountStr)) {
            binding.etAmount.setError("Enter amount");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            
            if (amount <= 0) {
                binding.etAmount.setError("Amount must be positive");
                return;
            }

            // Add money to goal
            viewModel.addMoney(savingGoal.getId(), amount);

            // Hide keyboard
            KeyboardUtils.hideKeyboard(requireActivity());

            // Show success message
            Toast.makeText(requireContext(), 
                "Added " + CurrencyUtils.formatWithoutDecimals(amount) + " to " + savingGoal.getName(),
                Toast.LENGTH_SHORT).show();

            // TODO: Show confetti animation here

            // Dismiss dialog
            dismiss();

        } catch (NumberFormatException e) {
            binding.etAmount.setError("Invalid amount");
        }
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        KeyboardUtils.hideKeyboard(requireActivity());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
