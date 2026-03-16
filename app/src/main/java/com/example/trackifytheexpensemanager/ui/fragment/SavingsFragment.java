package com.example.trackifytheexpensemanager.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.databinding.FragmentSavingsBinding;
import com.example.trackifytheexpensemanager.ui.adapter.SavingsGoalAdapter;
import com.example.trackifytheexpensemanager.ui.dialog.AddMoneyDialog;
import com.example.trackifytheexpensemanager.ui.dialog.AddSavingsSheet;
import com.example.trackifytheexpensemanager.ui.dialog.SavingsDetailSheet;
import com.example.trackifytheexpensemanager.ui.viewmodel.SavingsViewModel;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;

import java.util.List;

/**
 * SavingsFragment - Fragment for Savings Goals
 * 
 * Features:
 * - Display all savings goals in RecyclerView
 * - Summary card with totals and completed count
 * - Add money to goals via dialog
 * - Empty state handling
 * - Reactive UI with LiveData
 * 
 * @author Trackify Team
 */
public class SavingsFragment extends Fragment implements SavingsGoalAdapter.OnGoalClickListener {

    private FragmentSavingsBinding binding;
    private SavingsViewModel viewModel;
    private SavingsGoalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, 
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSavingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(SavingsViewModel.class);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup FAB
        setupFab();

        // Observe data
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new SavingsGoalAdapter();
        adapter.setOnGoalClickListener(this);
        
        binding.rvSavingsGoals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSavingsGoals.setAdapter(adapter);
    }

    private void setupFab() {
        binding.fabAddGoal.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
            AddSavingsSheet sheet = AddSavingsSheet.newInstance();
            sheet.show(getChildFragmentManager(), "AddSavingsSheet");
        });
    }

    private void observeData() {
        // Observe all goals
        viewModel.getAllGoals().observe(getViewLifecycleOwner(), goals -> {
            if (goals != null) {
                adapter.submitList(goals);
                toggleEmptyState(goals.isEmpty());
            }
        });

        // Observe total saved
        viewModel.getTotalSavedAmount().observe(getViewLifecycleOwner(), total -> {
            if (total != null) {
                binding.tvTotalSaved.setText(CurrencyUtils.formatWithoutDecimals(total));
            } else {
                binding.tvTotalSaved.setText(CurrencyUtils.formatWithoutDecimals(0));
            }
        });

        // Observe total target
        viewModel.getTotalTargetAmount().observe(getViewLifecycleOwner(), total -> {
            if (total != null) {
                binding.tvTotalTarget.setText(CurrencyUtils.formatWithoutDecimals(total));
            } else {
                binding.tvTotalTarget.setText(CurrencyUtils.formatWithoutDecimals(0));
            }
        });

        // Observe completed count
        viewModel.getCompletedGoalsCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                binding.tvCompletedCount.setText(String.valueOf(count));
            } else {
                binding.tvCompletedCount.setText("0");
            }
        });
    }

    private void toggleEmptyState(boolean isEmpty) {
        if (isEmpty) {
            binding.rvSavingsGoals.setVisibility(View.GONE);
            binding.emptyState.getRoot().setVisibility(View.VISIBLE);
            
            // Set empty state message
            binding.emptyState.tvEmptyMessage.setText("No Savings Goals Yet");
            binding.emptyState.tvEmptySubMessage.setText("Tap + to create your first savings goal");
            binding.emptyState.ivEmptyIcon.setImageResource(R.drawable.ic_cat_general);
        } else {
            binding.rvSavingsGoals.setVisibility(View.VISIBLE);
            binding.emptyState.getRoot().setVisibility(View.GONE);
        }
    }

    @Override
    public void onAddMoneyClick(SavingGoal goal) {
        // Show AddMoneyDialog
        AddMoneyDialog dialog = AddMoneyDialog.newInstance(goal);
        dialog.show(getChildFragmentManager(), "AddMoneyDialog");
    }

    @Override
    public void onGoalClick(SavingGoal goal) {
        // Open detail sheet to view/edit/delete goal
        SavingsDetailSheet detailSheet = SavingsDetailSheet.newInstance(goal);
        detailSheet.show(getChildFragmentManager(), "SavingsDetailSheet");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
