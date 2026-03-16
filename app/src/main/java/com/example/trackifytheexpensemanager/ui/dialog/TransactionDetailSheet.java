package com.example.trackifytheexpensemanager.ui.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.data.model.Transaction;
import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;
import com.example.trackifytheexpensemanager.databinding.DialogTransactionDetailBinding;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * TransactionDetailSheet - Shows transaction details with Edit/Delete options
 * 
 * @author Trackify Team
 */
public class TransactionDetailSheet extends BottomSheetDialogFragment {

    private static final String ARG_TRANSACTION_ID = "transaction_id";
    private static final String ARG_AMOUNT = "amount";
    private static final String ARG_TYPE = "type";
    private static final String ARG_DATE = "date";
    private static final String ARG_NOTE = "note";
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_ICON = "category_icon";
    private static final String ARG_PAYMENT_METHOD = "payment_method";

    private DialogTransactionDetailBinding binding;
    private HomeViewModel viewModel;
    private int transactionId;
    private Transaction transaction;

    public static TransactionDetailSheet newInstance(TransactionWithCategory transactionWithCategory) {
        TransactionDetailSheet sheet = new TransactionDetailSheet();
        Bundle args = new Bundle();
        
        Transaction t = transactionWithCategory.getTransaction();
        args.putInt(ARG_TRANSACTION_ID, t.getId());
        args.putDouble(ARG_AMOUNT, t.getAmount());
        args.putString(ARG_TYPE, t.getType());
        args.putLong(ARG_DATE, t.getDate());
        args.putString(ARG_NOTE, t.getNote());
        args.putInt(ARG_CATEGORY_ID, t.getCategoryId());
        args.putString(ARG_PAYMENT_METHOD, t.getPaymentMethod());
        
        if (transactionWithCategory.getCategory() != null) {
            args.putString(ARG_CATEGORY_NAME, transactionWithCategory.getCategory().getName());
            args.putString(ARG_CATEGORY_ICON, transactionWithCategory.getCategory().getIconName());
        }
        
        sheet.setArguments(args);
        return sheet;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new BottomSheetDialog(requireContext(), getTheme());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogTransactionDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        
        if (getArguments() != null) {
            transactionId = getArguments().getInt(ARG_TRANSACTION_ID);
            double amount = getArguments().getDouble(ARG_AMOUNT);
            String type = getArguments().getString(ARG_TYPE);
            long date = getArguments().getLong(ARG_DATE);
            String note = getArguments().getString(ARG_NOTE);
            int categoryId = getArguments().getInt(ARG_CATEGORY_ID);
            String categoryName = getArguments().getString(ARG_CATEGORY_NAME, "Unknown");
            String categoryIcon = getArguments().getString(ARG_CATEGORY_ICON, "💰");
            String paymentMethod = getArguments().getString(ARG_PAYMENT_METHOD, "Cash");
            
            // Create transaction object for editing
            transaction = new Transaction(
                amount,
                date,
                note,
                type,
                categoryId,
                null,
                paymentMethod
            );
            transaction.setId(transactionId);
            
            displayTransactionDetails(amount, type, date, note, categoryName, categoryIcon, paymentMethod);
        }
        
        setupListeners();
    }

    private void displayTransactionDetails(double amount, String type, long date, String note, 
                                          String categoryName, String categoryIcon, String paymentMethod) {
        // Amount
        binding.tvAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", amount));
        
        // Type with color
        binding.tvType.setText(type);
        if ("Income".equals(type)) {
            binding.tvType.setTextColor(0xFF00E676); // Neon Mint
        } else {
            binding.tvType.setTextColor(0xFFFF5252); // Fluorescent Red
        }
        
        // Category
        binding.tvCategoryIcon.setText(categoryIcon);
        binding.tvCategory.setText(categoryName);
        
        // Date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        binding.tvDate.setText(sdf.format(new Date(date)));
        
        // Payment Method
        binding.tvPaymentMethod.setText(paymentMethod);
        
        // Note
        if (note != null && !note.isEmpty() && !"No note".equals(note)) {
            binding.tvNote.setText(note);
        } else {
            binding.tvNote.setText("No note");
            binding.tvNote.setTextColor(0xFFA0A0A0);
        }
    }

    private void setupListeners() {
        // Edit button
        binding.btnEdit.setOnClickListener(v -> {
            dismiss();
            // Open AddTransactionDialog in edit mode
            AddTransactionDialog dialog = AddTransactionDialog.newInstanceForEdit(transaction);
            dialog.show(getParentFragmentManager(), "EditTransaction");
        });
        
        // Delete button
        binding.btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction? This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> deleteTransaction())
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteTransaction() {
        viewModel.deleteTransaction(transactionId, success -> {
            requireActivity().runOnUiThread(() -> {
                if (success) {
                    Toast.makeText(requireContext(), "Transaction deleted successfully", Toast.LENGTH_SHORT).show();
                    dismiss();
                } else {
                    Toast.makeText(requireContext(), "Failed to delete transaction", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
