package com.example.trackifytheexpensemanager.ui.home;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.ProfileActivity;
import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.TransactionWithCategory;
import com.example.trackifytheexpensemanager.databinding.FragmentHomeBinding;
import com.example.trackifytheexpensemanager.ui.adapter.TransactionAdapter;
import com.example.trackifytheexpensemanager.ui.adapter.BudgetAdapter;
import com.example.trackifytheexpensemanager.utils.ProfileManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog;
import com.example.trackifytheexpensemanager.ui.dialog.TransactionDetailSheet;
import com.example.trackifytheexpensemanager.utils.BillParser;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;
import com.example.trackifytheexpensemanager.utils.ExportHelper;
import com.example.trackifytheexpensemanager.utils.KeyboardUtils;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HomeFragment - Dashboard with balance card, quick actions, and recent transactions
 * 
 * Features:
 * - Collapsing toolbar effect
 * - Glass morphism balance card
 * - Slide-in animations for RecyclerView
 * - Toggle balance visibility
 * 
 * @author Trackify Team
 */
public class HomeFragment extends Fragment implements TransactionAdapter.OnTransactionClickListener {

    private static final String TAG = "HomeFragment";
    private static final int CAMERA_PERMISSION_CODE = 100;

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private TransactionAdapter adapter;
    private BudgetAdapter budgetAdapter;
    private boolean isBalanceVisible = true;
    private List<TransactionWithCategory> allTransactions;
    
    private TextRecognizer textRecognizer;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        
        // Initialize ML Kit Text Recognizer
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        
        // Setup camera launcher
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    if (imageBitmap != null) {
                        processReceiptImage(imageBitmap);
                    }
                }
            }
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        
        setupRecyclerView();
        setupListeners();
        observeData();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update profile UI every time fragment resumes
        updateProfileUI();
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(this);
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTransactions.setAdapter(adapter);
        
        // Hide keyboard on scroll
        binding.rvTransactions.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    KeyboardUtils.hideKeyboard(recyclerView);
                }
            }
        });
        
        // Apply slide-in animation from bottom
        LayoutAnimationController animationController = AnimationUtils.loadLayoutAnimation(
            requireContext(), R.anim.layout_animation_slide_from_bottom
        );
        binding.rvTransactions.setLayoutAnimation(animationController);
        
        // Setup budget RecyclerView
        budgetAdapter = new BudgetAdapter();
        binding.rvBudgets.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.rvBudgets.setAdapter(budgetAdapter);
    }

    private void setupListeners() {
        // Toggle balance visibility
        binding.ivToggleBalance.setOnClickListener(v -> toggleBalanceVisibility());
        
        // Quick action buttons
        binding.btnQuickAdd.setOnClickListener(v -> onQuickAddClick());
        binding.btnQuickSearch.setOnClickListener(v -> onQuickSearchClick());
        binding.btnQuickScan.setOnClickListener(v -> onQuickScanClick());
        binding.btnQuickStats.setOnClickListener(v -> onQuickStatsClick());
        
        // View all budgets
        binding.tvViewAllBudgets.setOnClickListener(v -> {
            // Navigate to Categories fragment via bottom navigation
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.navigation_categories);
            }
        });
    }

    private void observeData() {
        // Observe recent transactions
        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                allTransactions = transactions;
                adapter.submitList(transactions);
                binding.rvTransactions.scheduleLayoutAnimation();
                
                // Toggle empty state
                if (transactions.isEmpty()) {
                    binding.rvTransactions.setVisibility(View.GONE);
                    binding.emptyStateView.getRoot().setVisibility(View.VISIBLE);
                } else {
                    binding.rvTransactions.setVisibility(View.VISIBLE);
                    binding.emptyStateView.getRoot().setVisibility(View.GONE);
                }
            }
        });
        
        // Observe budget status
        viewModel.getCategoriesWithBudget().observe(getViewLifecycleOwner(), budgetList -> {
            if (budgetList != null && !budgetList.isEmpty()) {
                budgetAdapter.setBudgetList(budgetList);
                binding.layoutBudgetSection.setVisibility(View.VISIBLE);
            } else {
                binding.layoutBudgetSection.setVisibility(View.GONE);
            }
        });
        
        // Observe total income
        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            if (income != null) {
                binding.tvTotalIncome.setText(CurrencyUtils.formatWithoutDecimals(income));
            } else {
                binding.tvTotalIncome.setText("₹0");
            }
        });
        
        // Observe total expense
        viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
            if (expense != null) {
                binding.tvTotalExpense.setText(CurrencyUtils.formatWithoutDecimals(expense));
            } else {
                binding.tvTotalExpense.setText("₹0");
            }
        });
        
        // Calculate and display balance
        viewModel.getTotalIncome().observe(getViewLifecycleOwner(), income -> {
            viewModel.getTotalExpense().observe(getViewLifecycleOwner(), expense -> {
                double incomeValue = income != null ? income : 0;
                double expenseValue = expense != null ? expense : 0;
                double balance = incomeValue - expenseValue;
                updateBalanceDisplay(balance);
            });
        });
    }

    private void updateBalanceDisplay(double balance) {
        if (isBalanceVisible) {
            binding.tvTotalBalance.setText(CurrencyUtils.formatForDisplay(balance));
        } else {
            binding.tvTotalBalance.setText("••••••");
        }
    }

    private void toggleBalanceVisibility() {
        isBalanceVisible = !isBalanceVisible;
        
        // Update icon
        if (isBalanceVisible) {
            binding.ivToggleBalance.setImageResource(android.R.drawable.ic_menu_view);
        } else {
            binding.ivToggleBalance.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        }
        
        // Recalculate balance
        Double income = viewModel.getTotalIncome().getValue();
        Double expense = viewModel.getTotalExpense().getValue();
        double incomeValue = income != null ? income : 0;
        double expenseValue = expense != null ? expense : 0;
        double balance = incomeValue - expenseValue;
        updateBalanceDisplay(balance);
    }

    private String formatCurrency(double amount) {
        return CurrencyUtils.formatWithoutDecimals(amount);
    }

    /**
     * Load profile data and display in header
     */
    private void updateProfileUI() {
        ProfileManager profileManager = ProfileManager.getInstance(requireContext());
        
        // Load user name
        String name = profileManager.getName();
        binding.tvGreeting.setText("Hello, " + name + " 👋");
        
        // Load profile photo with cache busting
        String profileImagePath = profileManager.getProfileImage();
        if (profileImagePath != null) {
            if (profileImagePath.startsWith("avatar:")) {
                // It's an avatar resource ID
                try {
                    int resId = Integer.parseInt(profileImagePath.substring(7));
                    binding.ivProfilePhoto.setImageResource(resId);
                    binding.ivProfilePhoto.setScaleType(android.widget.ImageView.ScaleType.CENTER);
                    binding.ivProfilePhoto.setColorFilter(getResources().getColor(R.color.matte_gold, null));
                } catch (NumberFormatException e) {
                    // Fallback to default
                    binding.ivProfilePhoto.setImageResource(R.drawable.ic_person);
                }
            } else {
                // It's a file URI - use timestamp signature to force reload
                try {
                    android.net.Uri uri = android.net.Uri.parse(profileImagePath);
                    
                    // Use timestamp as signature to force cache refresh
                    long timestamp = System.currentTimeMillis();
                    
                    binding.ivProfilePhoto.setImageURI(null); // Clear first
                    binding.ivProfilePhoto.setImageURI(uri);
                    binding.ivProfilePhoto.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    binding.ivProfilePhoto.clearColorFilter();
                } catch (Exception e) {
                    // Fallback to default
                    binding.ivProfilePhoto.setImageResource(R.drawable.ic_person);
                }
            }
        } else {
            // No image set - show default
            binding.ivProfilePhoto.setImageResource(R.drawable.ic_person);
            binding.ivProfilePhoto.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            binding.ivProfilePhoto.setColorFilter(getResources().getColor(R.color.matte_gold, null));
        }
        
        // Set click listener to open ProfileActivity
        binding.ivProfilePhoto.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            startActivity(intent);
        });
    }

    // Quick action handlers
    private void onQuickAddClick() {
        // Open Add Transaction dialog
        com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog dialog = 
            new com.example.trackifytheexpensemanager.ui.dialog.AddTransactionDialog();
        dialog.show(getParentFragmentManager(), "AddTransactionDialog");
    }

    private void onQuickSearchClick() {
        // Navigate to search fragment
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(new com.example.trackifytheexpensemanager.SearchFragment());
        }
    }

    private void onQuickScanClick() {
        // Check camera permission
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            launchCamera();
        }
    }

    private void onQuickStatsClick() {
        // Navigate to Stats Fragment
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToStats();
        }
    }

    private void onQuickExportClick() {
        // Export to Excel
        if (allTransactions != null && !allTransactions.isEmpty()) {
            new Thread(() -> {
                String filePath = ExportHelper.exportToExcel(requireContext(), allTransactions);
                requireActivity().runOnUiThread(() -> {
                    ExportHelper.showExportResult(requireContext(), filePath);
                });
            }).start();
        } else {
            Toast.makeText(requireContext(), "No transactions to export", Toast.LENGTH_SHORT).show();
        }
    }

    private void onFabClick() {
        // TODO: Navigate to add transaction
    }

    @Override
    public void onTransactionClick(TransactionWithCategory transaction) {
        TransactionDetailSheet detailSheet = TransactionDetailSheet.newInstance(transaction);
        detailSheet.show(getParentFragmentManager(), "TransactionDetail");
    }

    /**
     * Launch camera to capture receipt
     */
    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            cameraLauncher.launch(takePictureIntent);
        } else {
            Toast.makeText(requireContext(), "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Process receipt image with ML Kit OCR
     */
    private void processReceiptImage(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        
        textRecognizer.process(image)
            .addOnSuccessListener(new OnSuccessListener<Text>() {
                @Override
                public void onSuccess(Text text) {
                    // Check if any text was detected
                    if (text.getTextBlocks().isEmpty()) {
                        Log.w(TAG, "OCR: No text blocks detected");
                        Toast.makeText(requireContext(), 
                            "No text visible. Please hold steady and try again.", 
                            Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    String detectedText = text.getText();
                    Log.d(TAG, "OCR Detected text: " + detectedText);
                    
                    // Use BillParser for smart total detection with weighted scoring
                    double amount = BillParser.parseBestAmount(detectedText);
                    
                    if (amount > 0) {
                        Log.d(TAG, "OCR: Found total amount: " + amount);
                        
                        // Warn user if amount seems unusually low (possible decimal error)
                        if (amount < 10) {
                            Toast.makeText(requireContext(), 
                                "Low amount detected (" + String.format("%.2f", amount) + "). Please check decimal.", 
                                Toast.LENGTH_LONG).show();
                        }
                        
                        // Open AddTransactionDialog with pre-filled amount
                        openAddTransactionWithAmount(amount);
                    } else {
                        Log.w(TAG, "OCR: Could not find total in text");
                        Toast.makeText(requireContext(), 
                            "Could not find total. Please enter manually.", 
                            Toast.LENGTH_LONG).show();
                        openAddTransactionWithAmount(0);
                    }
                }
            })
            .addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Log.e(TAG, "Text recognition failed", e);
                    Toast.makeText(requireContext(), 
                        "Failed to scan receipt. Please try again.", 
                        Toast.LENGTH_SHORT).show();
                }
            });
    }

    /**
     * Open AddTransactionDialog with pre-filled amount from OCR
     */
    private void openAddTransactionWithAmount(double amount) {
        Bundle args = new Bundle();
        args.putDouble("scanned_amount", amount);
        
        AddTransactionDialog dialog = new AddTransactionDialog();
        dialog.setArguments(args);
        dialog.show(getParentFragmentManager(), "AddTransactionDialog");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(requireContext(), 
                    "Camera permission is required to scan receipts", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_home, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_profile) {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_filter) {
            showDateRangePicker();
            return true;
        } else if (id == R.id.action_export) {
            onQuickExportClick();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    /**
     * Show MaterialDatePicker for date range filtering
     */
    private void showDateRangePicker() {
        MaterialDatePicker<androidx.core.util.Pair<Long, Long>> dateRangePicker =
            MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Select Date Range")
                .build();

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null && selection.first != null && selection.second != null) {
                long startDate = selection.first;
                long endDate = selection.second;
                
                // Filter transactions by date range
                if (allTransactions != null) {
                    List<TransactionWithCategory> filtered = 
                        com.example.trackifytheexpensemanager.utils.FilterHelper.filterByDateRange(
                            allTransactions, startDate, endDate
                        );
                    adapter.submitList(filtered);
                    
                    Toast.makeText(requireContext(), 
                        "Showing " + filtered.size() + " transactions", 
                        Toast.LENGTH_SHORT).show();
                }
            }
        });

        dateRangePicker.show(getParentFragmentManager(), "DATE_RANGE_PICKER");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
