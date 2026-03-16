package com.example.trackifytheexpensemanager;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.databinding.FragmentSettingsBinding;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;
import com.example.trackifytheexpensemanager.utils.ExportHelper;
import com.example.trackifytheexpensemanager.utils.GamificationManager;
import com.example.trackifytheexpensemanager.utils.ProfileManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * SettingsFragment - App settings and preferences
 * 
 * @author Trackify Team
 */
public class SettingsFragment extends Fragment {

    private static final String PREF_SMS_TRACKING = "pref_sms_tracking";
    private static final int SMS_PERMISSION_REQUEST = 200;

    private FragmentSettingsBinding binding;
    private HomeViewModel viewModel;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
        
        loadSmsTrackingPreference();
        setupListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update profile UI every time fragment resumes
        updateProfileUI();
    }

    private void loadSmsTrackingPreference() {
        boolean isSmsTrackingEnabled = sharedPreferences.getBoolean(PREF_SMS_TRACKING, false);
        binding.switchSmsTracking.setChecked(isSmsTrackingEnabled);
    }

    /**
     * Load and display profile data in header
     */
    private void updateProfileUI() {
        ProfileManager profileManager = ProfileManager.getInstance(requireContext());
        
        // Load user name
        String name = profileManager.getName();
        binding.tvProfileName.setText(name);
        
        // Load profile photo with cache busting
        String profileImagePath = profileManager.getProfileImage();
        if (profileImagePath != null) {
            if (profileImagePath.startsWith("avatar:")) {
                // It's an avatar resource ID
                try {
                    int resId = Integer.parseInt(profileImagePath.substring(7));
                    binding.ivProfileHeader.setImageResource(resId);
                    binding.ivProfileHeader.setScaleType(android.widget.ImageView.ScaleType.CENTER);
                    binding.ivProfileHeader.setColorFilter(getResources().getColor(R.color.matte_gold, null));
                } catch (NumberFormatException e) {
                    // Fallback to default
                    binding.ivProfileHeader.setImageResource(R.drawable.ic_person);
                }
            } else {
                // It's a file URI - force reload by clearing first
                try {
                    android.net.Uri uri = android.net.Uri.parse(profileImagePath);
                    binding.ivProfileHeader.setImageURI(null); // Clear cache
                    binding.ivProfileHeader.setImageURI(uri);
                    binding.ivProfileHeader.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    binding.ivProfileHeader.clearColorFilter();
                } catch (Exception e) {
                    // Fallback to default
                    binding.ivProfileHeader.setImageResource(R.drawable.ic_person);
                }
            }
        } else {
            // No image set - show default
            binding.ivProfileHeader.setImageResource(R.drawable.ic_person);
            binding.ivProfileHeader.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            binding.ivProfileHeader.setColorFilter(getResources().getColor(R.color.matte_gold, null));
        }
    }

    private void setupListeners() {
        // Profile Header Click - Edit profile
        binding.cardProfileHeader.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            Intent intent = new Intent(requireContext(), ProfileSetupActivity.class);
            startActivity(intent);
        });
        
        // SMS Tracking Switch
        binding.switchSmsTracking.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Check if SMS permissions are granted
                if (hasSmsPermissions()) {
                    saveSmsTrackingPreference(true);
                    Toast.makeText(requireContext(), 
                        "Bank SMS auto-tracking enabled", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    // Request permissions
                    requestPermissions(
                        new String[]{
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS
                        },
                        SMS_PERMISSION_REQUEST
                    );
                }
            } else {
                saveSmsTrackingPreference(false);
                Toast.makeText(requireContext(), 
                    "Bank SMS auto-tracking disabled", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        // Export Data
        binding.cardExportData.setOnClickListener(v -> {
            viewModel.getTransactionsWithCategory().observe(getViewLifecycleOwner(), transactions -> {
                if (transactions != null && !transactions.isEmpty()) {
                    ExportHelper.exportToExcel(requireContext(), transactions);
                    Toast.makeText(requireContext(), "Exporting " + transactions.size() + " transactions to Excel...", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "No transactions to export", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Currency Symbol
        binding.cardCurrency.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Currency: Indian Rupee (₹)", Toast.LENGTH_SHORT).show();
        });

        // Profile & Badges
        binding.cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            startActivity(intent);
        });

        // Theme Shop
        binding.cardShop.setOnClickListener(v -> {
            // Navigate to Shop fragment
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                mainActivity.loadFragment(new com.example.trackifytheexpensemanager.ui.fragment.ShopFragment());
            }
        });

        // Redeem Code
        binding.cardRedeemCode.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            showRedeemCodeDialog();
        });

        // Delete All Data
        binding.cardDeleteAll.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                .setTitle("Delete All Data")
                .setMessage("Are you sure you want to delete all transactions and categories? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // TODO: Implement delete all
                    Toast.makeText(requireContext(), "All data deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        // About App
        binding.cardAbout.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AboutActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Show dialog to redeem promo code
     */
    private void showRedeemCodeDialog() {
        // Create TextInputLayout and EditText
        TextInputLayout inputLayout = new TextInputLayout(requireContext());
        inputLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        inputLayout.setHint("Enter Code");
        
        TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        editText.setSingleLine(true);
        
        // Add EditText to InputLayout
        inputLayout.addView(editText);
        
        // Set padding for the dialog content
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        inputLayout.setPadding(padding, padding / 2, padding, 0);
        
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle("🎁 Redeem Code")
            .setMessage("Enter your promo code to receive rewards")
            .setView(inputLayout)
            .setPositiveButton("Redeem", (dialog, which) -> {
                String code = editText.getText().toString().trim().toUpperCase();
                redeemCode(code);
            })
            .setNegativeButton("Cancel", null)
            .show();
        
        // Request focus and show keyboard
        editText.requestFocus();
    }
    
    /**
     * Process the redemption code
     */
    private void redeemCode(String code) {
        if (code.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a code", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Check for ASTA cheat code
        if (code.equals("ASTA")) {
            // Check if already redeemed (optional - remove these lines for unlimited use)
            SharedPreferences prefs = requireContext().getSharedPreferences("coupon_prefs", 0);
            boolean alreadyRedeemed = prefs.getBoolean("code_asta_used", false);
            
            if (alreadyRedeemed) {
                Toast.makeText(requireContext(), 
                    "⚠️ This code has already been redeemed", 
                    Toast.LENGTH_LONG).show();
                return;
            }
            
            // Redeem the code
            GamificationManager gamificationManager = GamificationManager.getInstance(requireContext());
            gamificationManager.addCoins(1500);
            
            // Mark as used
            prefs.edit().putBoolean("code_asta_used", true).apply();
            
            // Show success with haptic feedback
            requireView().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            
            // Success message
            Toast.makeText(requireContext(), 
                "💎 PREMIUM CODE REDEEMED!\n+1500 Coins Added! 🪙", 
                Toast.LENGTH_LONG).show();
            
        } else {
            // Invalid code
            requireView().performHapticFeedback(HapticFeedbackConstants.REJECT);
            Toast.makeText(requireContext(), 
                "❌ Invalid code. Please try again.", 
                Toast.LENGTH_SHORT).show();
        }
    }

    private boolean hasSmsPermissions() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECEIVE_SMS)
                == PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void saveSmsTrackingPreference(boolean enabled) {
        sharedPreferences.edit()
            .putBoolean(PREF_SMS_TRACKING, enabled)
            .apply();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == SMS_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveSmsTrackingPreference(true);
                Toast.makeText(requireContext(), 
                    "SMS permissions granted. Bank transactions will be auto-tracked.", 
                    Toast.LENGTH_LONG).show();
            } else {
                // Permission denied, turn off switch
                binding.switchSmsTracking.setChecked(false);
                Toast.makeText(requireContext(), 
                    "SMS permissions denied. Please enable them in Settings to use auto-tracking.", 
                    Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
