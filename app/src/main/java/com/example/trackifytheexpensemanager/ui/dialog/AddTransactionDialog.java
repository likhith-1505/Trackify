package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.data.model.Transaction;
import com.example.trackifytheexpensemanager.databinding.DialogAddTransactionBinding;
import com.example.trackifytheexpensemanager.ui.adapter.CategoryChipAdapter;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;
import com.example.trackifytheexpensemanager.utils.BadgeManager;
import com.example.trackifytheexpensemanager.utils.GamificationManager;
import com.example.trackifytheexpensemanager.utils.KeyboardUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;

import java.util.Calendar;

/**
 * AddTransactionDialog - Bottom sheet for adding/editing income/expense
 * 
 * @author Trackify Team
 */
public class AddTransactionDialog extends BottomSheetDialogFragment {

    private static final String ARG_EDIT_MODE = "edit_mode";
    private static final String ARG_TRANSACTION_ID = "transaction_id";
    private static final String ARG_AMOUNT = "amount";
    private static final String ARG_TYPE = "type";
    private static final String ARG_NOTE = "note";
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_PAYMENT_METHOD = "payment_method";
    private static final String ARG_DATE = "date";

    private DialogAddTransactionBinding binding;
    private HomeViewModel viewModel;
    private String selectedType = "Expense";
    private CategoryChipAdapter categoryAdapter;
    private boolean isEditMode = false;
    private int transactionId = -1;
    private int initialCategoryId = -1;

    public static AddTransactionDialog newInstanceForEdit(Transaction transaction) {
        AddTransactionDialog dialog = new AddTransactionDialog();
        Bundle args = new Bundle();
        args.putBoolean(ARG_EDIT_MODE, true);
        args.putInt(ARG_TRANSACTION_ID, transaction.getId());
        args.putDouble(ARG_AMOUNT, transaction.getAmount());
        args.putString(ARG_TYPE, transaction.getType());
        args.putString(ARG_NOTE, transaction.getNote());
        args.putInt(ARG_CATEGORY_ID, transaction.getCategoryId());
        args.putString(ARG_PAYMENT_METHOD, transaction.getPaymentMethod());
        args.putLong(ARG_DATE, transaction.getDate());
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new BottomSheetDialog(requireContext(), getTheme());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddTransactionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        
        // Check if in edit mode or if amount was scanned
        if (getArguments() != null) {
            isEditMode = getArguments().getBoolean(ARG_EDIT_MODE, false);
            
            if (isEditMode) {
                transactionId = getArguments().getInt(ARG_TRANSACTION_ID);
                double amount = getArguments().getDouble(ARG_AMOUNT);
                selectedType = getArguments().getString(ARG_TYPE, "Expense");
                String note = getArguments().getString(ARG_NOTE);
                initialCategoryId = getArguments().getInt(ARG_CATEGORY_ID);
                String paymentMethod = getArguments().getString(ARG_PAYMENT_METHOD);
                
                // Pre-fill fields
                binding.etAmount.setText(String.valueOf(amount));
                binding.etNote.setText(note);
                binding.btnSave.setText("Update");
                
                // Pre-select payment method
                if (paymentMethod != null) {
                    if (paymentMethod.equalsIgnoreCase("UPI")) {
                        binding.chipUpi.setChecked(true);
                    } else if (paymentMethod.equalsIgnoreCase("Cash")) {
                        binding.chipCash.setChecked(true);
                    } else if (paymentMethod.equalsIgnoreCase("Card")) {
                        binding.chipCard.setChecked(true);
                    }
                }
            } else {
                // Check if amount was scanned from receipt
                double scannedAmount = getArguments().getDouble("scanned_amount", 0);
                if (scannedAmount > 0) {
                    binding.etAmount.setText(String.valueOf(scannedAmount));
                }
            }
        }
        
        setupCategoryGrid();
        setupTypeSelector();
        setupListeners();
        loadCategories();
    }

    private void setupCategoryGrid() {
        categoryAdapter = new CategoryChipAdapter((category, position) -> {
            // Category selected
        });
        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        binding.rvCategories.setAdapter(categoryAdapter);
    }

    private void setupTypeSelector() {
        // Set type based on mode (edit mode uses loaded type, insert mode defaults to Expense)
        if ("Income".equals(selectedType)) {
            binding.toggleType.check(binding.btnIncome.getId());
            binding.btnIncome.setBackgroundColor(Color.parseColor("#00E676"));
            binding.btnIncome.setTextColor(Color.WHITE);
            binding.btnExpense.setBackgroundColor(Color.TRANSPARENT);
            binding.btnExpense.setTextColor(Color.parseColor("#FFFFFF"));
        } else {
            binding.toggleType.check(binding.btnExpense.getId());
            binding.btnExpense.setBackgroundColor(Color.parseColor("#FF5252"));
            binding.btnExpense.setTextColor(Color.WHITE);
            binding.btnIncome.setBackgroundColor(Color.TRANSPARENT);
            binding.btnIncome.setTextColor(Color.parseColor("#FFFFFF"));
        }
    }

    private void setupListeners() {
        // Cash calculator icon
        binding.tilAmount.setEndIconOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            openCashCalculator();
        });
        
        // Type toggle
        binding.toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == binding.btnIncome.getId()) {
                    selectedType = "Income";
                    binding.btnIncome.setBackgroundColor(Color.parseColor("#00E676"));
                    binding.btnIncome.setTextColor(Color.WHITE);
                    binding.btnExpense.setBackgroundColor(Color.TRANSPARENT);
                    binding.btnExpense.setTextColor(Color.parseColor("#FFFFFF"));
                    loadCategories();
                } else if (checkedId == binding.btnExpense.getId()) {
                    selectedType = "Expense";
                    binding.btnExpense.setBackgroundColor(Color.parseColor("#FF5252"));
                    binding.btnExpense.setTextColor(Color.WHITE);
                    binding.btnIncome.setBackgroundColor(Color.TRANSPARENT);
                    binding.btnIncome.setTextColor(Color.parseColor("#FFFFFF"));
                    loadCategories();
                }
            }
        });
        
        // Save button
        binding.btnSave.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            KeyboardUtils.hideKeyboard(v);
            saveTransaction();
        });
        
        // Cancel button
        binding.btnCancel.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            KeyboardUtils.hideKeyboard(v);
            dismiss();
        });
    }

    private void loadCategories() {
        viewModel.getCategoriesByType(selectedType).observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                categoryAdapter.setCategories(categories);
                
                // In edit mode, select the initial category
                if (isEditMode && initialCategoryId != -1) {
                    for (int i = 0; i < categories.size(); i++) {
                        if (categories.get(i).getId() == initialCategoryId) {
                            categoryAdapter.setSelectedPosition(i);
                            return;
                        }
                    }
                }
                
                // Otherwise select first category
                if (!categories.isEmpty()) {
                    categoryAdapter.setSelectedPosition(0);
                }
            }
        });
    }

    private void saveTransaction() {
        String amountStr = binding.etAmount.getText().toString().trim();
        String note = binding.etNote.getText().toString().trim();
        
        if (amountStr.isEmpty()) {
            binding.etAmount.setError("Enter amount");
            return;
        }
        
        Category selectedCategory = categoryAdapter.getSelectedCategory();
        if (selectedCategory == null) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountStr);
            
            if (amount <= 0) {
                binding.etAmount.setError("Amount must be greater than 0");
                return;
            }
            
            // Get selected payment mode
            int selectedChipId = binding.cgPaymentMode.getCheckedChipId();
            String paymentMode = "UPI"; // Default
            
            if (selectedChipId != -1) {
                Chip selectedChip = binding.getRoot().findViewById(selectedChipId);
                if (selectedChip != null) {
                    paymentMode = selectedChip.getText().toString();
                }
            }
            
            // Create transaction
            Transaction transaction = new Transaction(
                amount,
                isEditMode ? getArguments().getLong("date", Calendar.getInstance().getTimeInMillis()) : Calendar.getInstance().getTimeInMillis(),
                note.isEmpty() ? "" : note,
                selectedType,
                selectedCategory.getId(),
                null,
                paymentMode
            );
            
            if (isEditMode) {
                // Update existing transaction
                transaction.setId(transactionId);
                viewModel.updateTransaction(transaction, success -> {
                    requireActivity().runOnUiThread(() -> {
                        if (success) {
                            Toast.makeText(requireContext(), 
                                "Transaction updated successfully!", 
                                Toast.LENGTH_SHORT).show();
                            dismiss();
                        } else {
                            Toast.makeText(requireContext(), 
                                "Failed to update transaction", 
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            } else {
                // Insert new transaction
                viewModel.insertTransaction(transaction, id -> {
                    requireActivity().runOnUiThread(() -> {
                        // Award XP for adding transaction
                        GamificationManager gamificationManager = GamificationManager.getInstance(requireContext());
                        boolean leveledUp = gamificationManager.addXP(50);
                        
                        // Check for badge unlocks
                        BadgeManager badgeManager = new BadgeManager(requireContext());
                        badgeManager.checkBadgeUnlocks(badges -> {
                            requireActivity().runOnUiThread(() -> {
                                for (com.example.trackifytheexpensemanager.data.model.Badge badge : badges) {
                                    // Show animated badge unlock dialog
                                    BadgeUnlockDialog unlockDialog = BadgeUnlockDialog.newInstance(badge);
                                    unlockDialog.show(getParentFragmentManager(), "BadgeUnlockDialog");
                                }
                            });
                        });
                        
                        if (leveledUp) {
                            // Show epic level up dialog
                            com.example.trackifytheexpensemanager.data.model.UserGameStats stats = 
                                gamificationManager.getCurrentStats();
                            if (stats != null) {
                                int bonusCoins = stats.getLevel() * 100;
                                LevelUpDialog levelUpDialog = LevelUpDialog.newInstance(
                                    stats.getLevel(), 
                                    bonusCoins
                                );
                                levelUpDialog.show(getParentFragmentManager(), "LevelUpDialog");
                            }
                            
                            Toast.makeText(requireContext(), 
                                "🎉 " + selectedType + " of ₹" + amount + " added!", 
                                Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(), 
                                selectedType + " of ₹" + amount + " added! +50 XP", 
                                Toast.LENGTH_SHORT).show();
                        }
                        dismiss();
                    });
                });
            }
            
        } catch (NumberFormatException e) {
            binding.etAmount.setError("Invalid amount");
        }
    }

    /**
     * Open cash calculator sheet
     */
    private void openCashCalculator() {
        CashCounterSheet sheet = CashCounterSheet.newInstance();
        sheet.setOnAmountSelectedListener(amount -> {
            binding.etAmount.setText(String.valueOf((int) amount));
        });
        sheet.show(getChildFragmentManager(), "CashCounterSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
