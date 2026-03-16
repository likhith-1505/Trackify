package com.example.trackifytheexpensemanager;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trackifytheexpensemanager.databinding.FragmentCategoriesBinding;
import com.example.trackifytheexpensemanager.ui.adapter.CategoryAdapter;
import com.example.trackifytheexpensemanager.ui.dialog.AddCategoryDialog;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * CategoriesFragment - Manage expense/income categories
 * 
 * @author Trackify Team
 */
public class CategoriesFragment extends Fragment {

    private FragmentCategoriesBinding binding;
    private HomeViewModel viewModel;
    private CategoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        
        setupRecyclerView();
        observeCategories();
        setupListeners();
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(
            category -> {
                // Handle edit
                AddCategoryDialog dialog = AddCategoryDialog.newInstance(category);
                dialog.show(getChildFragmentManager(), "EditCategoryDialog");
            },
            category -> {
                // Handle delete - confirmation is in adapter
                viewModel.deleteCategory(category);
                Toast.makeText(requireContext(), category.getName() + " deleted", Toast.LENGTH_SHORT).show();
            }
        );
        binding.rvCategoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategoryList.setAdapter(adapter);
    }

    private void observeCategories() {
        viewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                adapter.submitList(categories);
            }
        });
    }

    private void setupListeners() {
        binding.fabAddCategory.setOnClickListener(v -> {
            AddCategoryDialog dialog = AddCategoryDialog.newInstance();
            dialog.show(getChildFragmentManager(), "AddCategoryDialog");
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Override MainActivity FAB for category management
        MainActivity activity = (MainActivity) requireActivity();
        FloatingActionButton mainFab = activity.findViewById(R.id.fab_add_transaction);
        if (mainFab != null) {
            mainFab.setImageResource(R.drawable.ic_category);
            mainFab.setOnClickListener(v -> {
                AddCategoryDialog dialog = AddCategoryDialog.newInstance();
                dialog.show(getChildFragmentManager(), "AddCategoryDialog");
            });
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Restore MainActivity FAB to add transaction
        MainActivity activity = (MainActivity) requireActivity();
        FloatingActionButton mainFab = activity.findViewById(R.id.fab_add_transaction);
        if (mainFab != null) {
            mainFab.setImageResource(android.R.drawable.ic_input_add);
            mainFab.setOnClickListener(v -> {
                com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog dialog = 
                    new com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog();
                dialog.show(activity.getSupportFragmentManager(), "AddTransactionDialog");
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
