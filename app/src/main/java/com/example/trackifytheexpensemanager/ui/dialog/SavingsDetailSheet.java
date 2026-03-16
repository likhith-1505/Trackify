package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.SheetSavingsDetailBinding;
import com.example.trackifytheexpensemanager.ui.viewmodel.SavingsViewModel;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;
import com.example.trackifytheexpensemanager.utils.SavingsHelper;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/**
 * Bottom sheet for viewing and managing a savings goal
 * Features:
 * - View goal details with circular progress
 * - Add money to goal
 * - Edit goal details
 * - Delete goal with confirmation
 * 
 * @author Trackify Team
 */
public class SavingsDetailSheet extends BottomSheetDialogFragment {

    private static final String ARG_GOAL = "goal";
    
    private SheetSavingsDetailBinding binding;
    private SavingsViewModel viewModel;
    private SavingGoal goal;

    public static SavingsDetailSheet newInstance(SavingGoal goal) {
        SavingsDetailSheet fragment = new SavingsDetailSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GOAL, goal);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        
        // Set full screen height for better UX
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialogInterface;
            View bottomSheet = bottomSheetDialog.findViewById(
                com.google.android.material.R.id.design_bottom_sheet
            );
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetSavingsDetailBinding.inflate(inflater, container, false);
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
        
        // Display goal details
        displayGoalDetails();
        
        // Setup listeners
        setupListeners();
    }

    /**
     * Displays all goal details in the UI
     */
    private void displayGoalDetails() {
        // Header
        binding.tvGoalName.setText(goal.getName());
        binding.tvCategory.setText(SavingsHelper.getCategoryDisplayName(goal.getCategoryType()));
        
        // Set category icon
        int iconResId = SavingsHelper.getIconForCategory(goal.getCategoryType());
        binding.ivCategoryIcon.setImageResource(iconResId);
        
        // Progress
        int progressPercent = goal.getProgressPercentage();
        binding.circularProgress.setProgress(progressPercent);
        binding.tvProgressPercent.setText(progressPercent + "%");
        
        // Amounts
        binding.tvSavedAmount.setText(CurrencyUtils.formatWithoutDecimals(goal.getSavedAmount()));
        binding.tvRemainingAmount.setText(CurrencyUtils.formatWithoutDecimals(goal.getRemainingAmount()));
        binding.tvTargetAmount.setText(CurrencyUtils.formatWithoutDecimals(goal.getTargetAmount()));
        
        // Reminder
        String reminderText = SavingsHelper.getReminderDisplayName(goal.getReminderFrequency());
        binding.tvReminderFrequency.setText(reminderText);
        
        // Motivation
        String motivation = goal.getMotivationText();
        if (motivation == null || motivation.isEmpty()) {
            motivation = SavingsHelper.getMotivationForCategory(goal.getCategoryType());
        }
        binding.tvMotivation.setText(motivation);
        
        // Hide reminder card if no reminder
        if (SavingsHelper.REMINDER_NEVER.equals(goal.getReminderFrequency())) {
            binding.cardReminderInfo.setVisibility(View.GONE);
        }
        
        // Disable add money button if goal is completed
        if (goal.isCompleted()) {
            binding.btnAddMoney.setEnabled(false);
            binding.btnAddMoney.setText("🎉 Goal Completed!");
            binding.btnAddMoney.setBackgroundTintList(
                getResources().getColorStateList(R.color.success, null));
            
            // Show success message
            binding.tvMotivation.setText("🏆 Amazing! You've achieved your goal! Keep saving for more dreams!");
            
            // Change progress color to gold
            binding.circularProgress.setIndicatorColor(
                getResources().getColor(R.color.matte_gold, null));
        }
    }

    /**
     * Setup button click listeners
     */
    private void setupListeners() {
        // Add Money
        binding.btnAddMoney.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            showAddMoneyDialog();
        });
        
        // Edit Goal
        binding.btnEdit.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            openEditDialog();
        });
        
        // Delete Goal
        binding.btnDelete.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            showDeleteConfirmation();
        });
    }

    /**
     * Shows dialog to add money to the goal
     */
    private void showAddMoneyDialog() {
        AddMoneySheet addMoneySheet = AddMoneySheet.newInstance(goal);
        addMoneySheet.setOnMoneyAddedListener((amount, isCompleted) -> {
            // Refresh UI
            displayGoalDetails();
            
            // Celebrate if completed
            if (isCompleted) {
                celebrateCompletion();
            }
        });
        addMoneySheet.show(getChildFragmentManager(), "AddMoneySheet");
    }

    /**
     * Adds money to the goal and updates UI
     */
    private void addMoneyToGoal(double amount) {
        viewModel.addMoney(goal.getId(), amount);
        
        // Update local goal object
        goal.setSavedAmount(goal.getSavedAmount() + amount);
        
        // Refresh UI
        displayGoalDetails();
        
        // Show success message
        boolean isCompleted = goal.isCompleted();
        String message = isCompleted 
            ? "🎉 Congratulations! Goal completed!" 
            : "✅ Added " + CurrencyUtils.formatWithoutDecimals(amount);
        
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
        
        // Haptic feedback for completion
        if (isCompleted) {
            binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
    }

    /**
     * Opens the edit dialog (AddSavingsSheet in edit mode)
     */
    private void openEditDialog() {
        dismiss(); // Close detail sheet first
        
        AddSavingsSheet editSheet = AddSavingsSheet.newInstance(goal);
        editSheet.show(getParentFragmentManager(), "EditSavingsSheet");
    }

    /**
     * Shows confirmation dialog before deleting goal
     */
    private void showDeleteConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle("⚠️ Delete Goal?")
            .setMessage("Are you sure you want to delete \"" + goal.getName() + "\"?\n\n" +
                       "Current saved amount: " + CurrencyUtils.formatWithoutDecimals(goal.getSavedAmount()) + 
                       "\n\nThis action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> deleteGoal())
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Deletes the goal from database
     */
    private void deleteGoal() {
        viewModel.delete(goal);
        
        // Show snackbar in parent fragment
        if (getParentFragment() != null) {
            View parentView = getParentFragment().getView();
            if (parentView != null) {
                Snackbar.make(parentView, 
                    "🗑️ Goal Deleted: " + goal.getName(), 
                    Snackbar.LENGTH_LONG).show();
            }
        }
        
        // Dismiss sheet
        dismiss();
    }
    
    /**
     * Celebrates goal completion with haptic feedback and visual changes
     */
    private void celebrateCompletion() {
        // Long press haptic for celebration
        binding.getRoot().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        
        // Animate the progress bar
        binding.circularProgress.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(300)
            .withEndAction(() -> {
                binding.circularProgress.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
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
