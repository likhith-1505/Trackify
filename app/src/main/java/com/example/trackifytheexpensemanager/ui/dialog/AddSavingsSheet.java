package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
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
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.SheetAddSavingsBinding;
import com.example.trackifytheexpensemanager.ui.adapter.SavingsCategoryAdapter;
import com.example.trackifytheexpensemanager.ui.viewmodel.SavingsViewModel;
import com.example.trackifytheexpensemanager.utils.SavingsHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * AddSavingsSheet - Premium multi-step savings goal wizard
 * 
 * Features:
 * - Step 1: Category selection with grid layout
 * - Step 2: Goal details (name, target, initial deposit)
 * - Step 3: Reminder frequency selection
 * - Dynamic motivational quotes based on category
 * - Smooth animations between steps
 * 
 * @author Trackify Team
 */
public class AddSavingsSheet extends BottomSheetDialogFragment {

    private static final String ARG_GOAL = "goal";
    
    private SheetAddSavingsBinding binding;
    private SavingsViewModel viewModel;
    private SavingsCategoryAdapter categoryAdapter;
    
    private String selectedCategory = null;
    private String selectedReminderFrequency = SavingsHelper.REMINDER_NEVER;
    private SavingGoal existingGoal = null; // For edit mode
    private boolean isEditMode = false;

    public static AddSavingsSheet newInstance() {
        return new AddSavingsSheet();
    }
    
    public static AddSavingsSheet newInstance(SavingGoal goal) {
        AddSavingsSheet fragment = new AddSavingsSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GOAL, goal);
        fragment.setArguments(args);
        return fragment;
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
        binding = SheetAddSavingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(SavingsViewModel.class);
        
        // Check for edit mode
        if (getArguments() != null && getArguments().containsKey(ARG_GOAL)) {
            existingGoal = (SavingGoal) getArguments().getSerializable(ARG_GOAL);
            isEditMode = existingGoal != null;
        }

        // Setup components
        setupCategoryGrid();
        setupReminderChips();
        setupCreateButton();
        
        // Pre-fill fields if editing
        if (isEditMode) {
            preFillFields();
        }
    }

    private void setupCategoryGrid() {
        categoryAdapter = new SavingsCategoryAdapter();
        categoryAdapter.setOnCategorySelectedListener(category -> {
            selectedCategory = category;
            onCategorySelected(category);
        });

        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        binding.rvCategories.setAdapter(categoryAdapter);
    }

    private void setupReminderChips() {
        // Weekly chip
        binding.chipWeekly.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            selectedReminderFrequency = SavingsHelper.REMINDER_WEEKLY;
        });

        // Monthly chip
        binding.chipMonthly.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            selectedReminderFrequency = SavingsHelper.REMINDER_MONTHLY;
        });

        // No reminder chip
        binding.chipNoReminder.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            selectedReminderFrequency = SavingsHelper.REMINDER_NEVER;
        });
    }

    private void setupCreateButton() {
        // Change button text if editing
        if (isEditMode) {
            binding.btnCreateGoal.setText("Update Goal");
        }
        
        binding.btnCreateGoal.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (isEditMode) {
                updateGoal();
            } else {
                createGoal();
            }
        });
    }

    private void onCategorySelected(String category) {
        // Auto-fill goal name
        String displayName = SavingsHelper.getCategoryDisplayName(category);
        binding.etGoalName.setText("My " + displayName);

        // Update motivational quote
        String motivation = SavingsHelper.getMotivationForCategory(category);
        binding.tvMotivation.setText(motivation);

        // Show steps 2 and 3 with animation
        showStep2();
        showStep3();
        showFooter();
    }

    private void showStep2() {
        binding.step2Container.setVisibility(View.VISIBLE);
        binding.step2Container.animate()
            .alpha(1f)
            .setDuration(300)
            .start();
    }

    private void showStep3() {
        binding.step3Container.setVisibility(View.VISIBLE);
        binding.step3Container.animate()
            .alpha(1f)
            .setDuration(300)
            .setStartDelay(150)
            .start();
    }

    private void showFooter() {
        binding.footerContainer.setVisibility(View.VISIBLE);
        binding.footerContainer.animate()
            .alpha(1f)
            .setDuration(300)
            .setStartDelay(300)
            .start();
    }
    
    /**
     * Pre-fills form fields with existing goal data for editing
     */
    private void preFillFields() {
        if (existingGoal == null) return;
        
        // Set category
        selectedCategory = existingGoal.getCategoryType();
        
        // Fill form fields
        binding.etGoalName.setText(existingGoal.getName());
        binding.etTargetAmount.setText(String.valueOf((int) existingGoal.getTargetAmount()));
        binding.etInitialDeposit.setText(String.valueOf((int) existingGoal.getSavedAmount()));
        binding.etInitialDeposit.setHint("Current Amount");
        
        // Set reminder frequency
        selectedReminderFrequency = existingGoal.getReminderFrequency();
        if (SavingsHelper.REMINDER_WEEKLY.equals(selectedReminderFrequency)) {
            binding.chipWeekly.setChecked(true);
        } else if (SavingsHelper.REMINDER_MONTHLY.equals(selectedReminderFrequency)) {
            binding.chipMonthly.setChecked(true);
        } else {
            binding.chipNoReminder.setChecked(true);
        }
        
        // Set motivation
        String motivation = existingGoal.getMotivationText();
        if (motivation == null || motivation.isEmpty()) {
            motivation = SavingsHelper.getMotivationForCategory(selectedCategory);
        }
        binding.tvMotivation.setText(motivation);
        
        // Show all steps immediately
        binding.step2Container.setVisibility(View.VISIBLE);
        binding.step2Container.setAlpha(1f);
        binding.step3Container.setVisibility(View.VISIBLE);
        binding.step3Container.setAlpha(1f);
        binding.footerContainer.setVisibility(View.VISIBLE);
        binding.footerContainer.setAlpha(1f);
        
        // Notify adapter to highlight selected category
        if (categoryAdapter != null) {
            categoryAdapter.setSelectedCategory(selectedCategory);
        }
    }

    private void createGoal() {
        // Validate category
        if (selectedCategory == null) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate goal name
        String goalName = binding.etGoalName.getText().toString().trim();
        if (TextUtils.isEmpty(goalName)) {
            binding.etGoalName.setError("Goal name is required");
            return;
        }

        // Validate target amount
        String targetAmountStr = binding.etTargetAmount.getText().toString().trim();
        if (TextUtils.isEmpty(targetAmountStr)) {
            binding.etTargetAmount.setError("Target amount is required");
            return;
        }

        try {
            double targetAmount = Double.parseDouble(targetAmountStr);
            if (targetAmount <= 0) {
                binding.etTargetAmount.setError("Amount must be positive");
                return;
            }

            // Get initial deposit (optional)
            double initialDeposit = 0;
            String initialDepositStr = binding.etInitialDeposit.getText().toString().trim();
            if (!TextUtils.isEmpty(initialDepositStr)) {
                initialDeposit = Double.parseDouble(initialDepositStr);
            }

            // Get color and icon for category
            String color = SavingsHelper.getColorForCategory(selectedCategory);
            String icon = selectedCategory; // Use category as icon identifier

            // Create SavingGoal object
            SavingGoal goal = new SavingGoal(goalName, targetAmount, initialDeposit, color, icon);
            goal.setCategoryType(selectedCategory);
            goal.setReminderFrequency(selectedReminderFrequency);
            
            // Calculate next reminder timestamp
            long nextReminder = SavingsHelper.calculateNextReminder(
                selectedReminderFrequency, System.currentTimeMillis());
            goal.setNextReminderTimestamp(nextReminder);
            
            // Set motivational text
            String motivation = SavingsHelper.getMotivationForCategory(selectedCategory);
            goal.setMotivationText(motivation);

            // Insert into database
            viewModel.insert(goal);

            // Show success message
            Toast.makeText(requireContext(), 
                "Goal created successfully! " + motivation, 
                Toast.LENGTH_LONG).show();

            // Dismiss dialog
            dismiss();

        } catch (NumberFormatException e) {
            binding.etTargetAmount.setError("Invalid amount");
        }
    }
    
    /**
     * Updates existing goal with new values
     */
    private void updateGoal() {
        if (existingGoal == null) return;
        
        // Validate goal name
        String goalName = binding.etGoalName.getText().toString().trim();
        if (TextUtils.isEmpty(goalName)) {
            binding.etGoalName.setError("Goal name is required");
            return;
        }

        // Validate target amount
        String targetAmountStr = binding.etTargetAmount.getText().toString().trim();
        if (TextUtils.isEmpty(targetAmountStr)) {
            binding.etTargetAmount.setError("Target amount is required");
            return;
        }

        try {
            double targetAmount = Double.parseDouble(targetAmountStr);
            if (targetAmount <= 0) {
                binding.etTargetAmount.setError("Amount must be positive");
                return;
            }

            // Get current saved amount
            double savedAmount = existingGoal.getSavedAmount();
            String currentAmountStr = binding.etInitialDeposit.getText().toString().trim();
            if (!TextUtils.isEmpty(currentAmountStr)) {
                savedAmount = Double.parseDouble(currentAmountStr);
            }

            // Update goal fields
            existingGoal.setName(goalName);
            existingGoal.setTargetAmount(targetAmount);
            existingGoal.setSavedAmount(savedAmount);
            existingGoal.setCategoryType(selectedCategory != null ? selectedCategory : existingGoal.getCategoryType());
            existingGoal.setReminderFrequency(selectedReminderFrequency);
            
            // Update color and icon if category changed
            if (selectedCategory != null) {
                String color = SavingsHelper.getColorForCategory(selectedCategory);
                existingGoal.setColor(color);
                existingGoal.setIcon(selectedCategory);
                
                // Update motivation
                String motivation = SavingsHelper.getMotivationForCategory(selectedCategory);
                existingGoal.setMotivationText(motivation);
            }
            
            // Recalculate next reminder if frequency changed
            long nextReminder = SavingsHelper.calculateNextReminder(
                selectedReminderFrequency, System.currentTimeMillis());
            existingGoal.setNextReminderTimestamp(nextReminder);

            // Update in database
            viewModel.update(existingGoal);

            // Show success message
            Toast.makeText(requireContext(), 
                "✅ Goal updated successfully!", 
                Toast.LENGTH_SHORT).show();

            // Dismiss dialog
            dismiss();

        } catch (NumberFormatException e) {
            binding.etTargetAmount.setError("Invalid amount");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
