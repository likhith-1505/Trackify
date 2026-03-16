package com.example.trackifytheexpensemanager;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;
import com.example.trackifytheexpensemanager.databinding.FragmentSearchBinding;
import com.example.trackifytheexpensemanager.ui.adapter.TransactionAdapter;
import com.example.trackifytheexpensemanager.ui.dialog.TransactionDetailSheet;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;

import java.util.List;

/**
 * SearchFragment - Search transactions by note or category
 * 
 * @author Trackify Team
 */
public class SearchFragment extends Fragment implements TransactionAdapter.OnTransactionClickListener {

    private FragmentSearchBinding binding;
    private HomeViewModel viewModel;
    private TransactionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        
        setupRecyclerView();
        setupSearchView();
        
        // Show empty state initially
        showEmptyState("Start typing to search");
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(this);
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(adapter);
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    showEmptyState("Start typing to search");
                    adapter.submitList(null);
                    binding.tvResultsCount.setText("0 results");
                } else {
                    performSearch(newText);
                }
                return true;
            }
        });
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            showEmptyState("Start typing to search");
            return;
        }

        // Remove previous observers
        viewModel.searchTransactions(query).observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null && !transactions.isEmpty()) {
                showResults(transactions);
            } else {
                showEmptyState("No results found for \"" + query + "\"");
            }
        });
    }

    private void showResults(List<TransactionWithCategory> transactions) {
        binding.layoutEmptyState.setVisibility(View.GONE);
        binding.rvSearchResults.setVisibility(View.VISIBLE);
        
        adapter.submitList(transactions);
        
        int count = transactions.size();
        binding.tvResultsCount.setText(count + (count == 1 ? " result" : " results"));
    }

    private void showEmptyState(String message) {
        binding.rvSearchResults.setVisibility(View.GONE);
        binding.layoutEmptyState.setVisibility(View.VISIBLE);
        binding.tvEmptyMessage.setText(message);
        binding.tvResultsCount.setText("0 results");
    }

    @Override
    public void onTransactionClick(TransactionWithCategory transaction) {
        TransactionDetailSheet detailSheet = TransactionDetailSheet.newInstance(transaction);
        detailSheet.show(getParentFragmentManager(), "TransactionDetail");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
