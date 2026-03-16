package com.example.trackifytheexpensemanager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.base.BaseActivity;
import com.example.trackifytheexpensemanager.databinding.ActivityProfileSetupBinding;
import com.example.trackifytheexpensemanager.utils.AvatarHelper;
import com.example.trackifytheexpensemanager.utils.ImageUtils;
import com.example.trackifytheexpensemanager.utils.ProfileManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

/**
 * ProfileSetupActivity - Initial profile creation screen
 * 
 * Features:
 * - Profile image selection (Gallery or Avatar)
 * - Name input
 * - Save to ProfileManager
 * 
 * @author Trackify Team
 */
public class ProfileSetupActivity extends BaseActivity<ActivityProfileSetupBinding> {

    private ProfileManager profileManager;
    private Uri selectedImageUri;
    private Integer selectedAvatarResId;
    private boolean isAvatarSelected = false;

    // Gallery picker launcher
    private final ActivityResultLauncher<String> galleryLauncher = 
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                handleGalleryImage(uri);
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        profileManager = ProfileManager.getInstance(this);
    }

    @Override
    protected ActivityProfileSetupBinding getViewBinding() {
        return ActivityProfileSetupBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void setupListeners() {
        super.setupListeners();

        // Profile image click - Show bottom sheet
        binding.ivProfile.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            showImagePickerBottomSheet();
        });

        // Continue button
        binding.btnContinue.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            handleContinue();
        });
    }

    /**
     * Show bottom sheet with image selection options
     */
    private void showImagePickerBottomSheet() {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
            .inflate(R.layout.bottom_sheet_image_picker, null);
        
        MaterialButton btnGallery = sheetView.findViewById(R.id.btn_gallery);
        MaterialButton btnAvatar = sheetView.findViewById(R.id.btn_avatar);

        // Gallery option
        btnGallery.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            bottomSheet.dismiss();
            openGallery();
        });

        // Avatar option
        btnAvatar.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            bottomSheet.dismiss();
            showAvatarSelector();
        });

        bottomSheet.setContentView(sheetView);
        bottomSheet.show();
    }

    /**
     * Open gallery to pick image
     */
    private void openGallery() {
        galleryLauncher.launch("image/*");
    }

    /**
     * Handle image selected from gallery
     */
    private void handleGalleryImage(Uri uri) {
        selectedImageUri = uri;
        isAvatarSelected = false;
        selectedAvatarResId = null;

        // Display image in ImageView
        binding.ivProfile.setImageURI(uri);
        binding.ivProfile.setScaleType(ImageView.ScaleType.CENTER_CROP);
        binding.ivProfile.clearColorFilter();
        
        Toast.makeText(this, "Image selected from gallery", Toast.LENGTH_SHORT).show();
    }

    /**
     * Show avatar selector bottom sheet
     */
    private void showAvatarSelector() {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
            .inflate(R.layout.bottom_sheet_avatar_selector, null);
        
        RecyclerView rvAvatars = sheetView.findViewById(R.id.rv_avatars);
        rvAvatars.setLayoutManager(new GridLayoutManager(this, 4));

        // Create adapter
        AvatarAdapter adapter = new AvatarAdapter(AvatarHelper.getAvatarList(), avatarResId -> {
            handleAvatarSelected(avatarResId);
            bottomSheet.dismiss();
        });
        rvAvatars.setAdapter(adapter);

        bottomSheet.setContentView(sheetView);
        bottomSheet.show();
    }

    /**
     * Handle avatar selected
     */
    private void handleAvatarSelected(int avatarResId) {
        selectedAvatarResId = avatarResId;
        isAvatarSelected = true;
        selectedImageUri = null;

        // Display avatar in ImageView
        binding.ivProfile.setImageResource(avatarResId);
        binding.ivProfile.setScaleType(ImageView.ScaleType.CENTER);
        binding.ivProfile.setColorFilter(getColor(R.color.matte_gold));
        
        Toast.makeText(this, "Avatar selected", Toast.LENGTH_SHORT).show();
    }

    /**
     * Handle continue button click
     */
    private void handleContinue() {
        String name = binding.etName.getText().toString().trim();

        // Validate name
        if (TextUtils.isEmpty(name)) {
            binding.tilName.setError("Please enter your name");
            binding.etName.requestFocus();
            return;
        }

        binding.tilName.setError(null);

        // Save name
        profileManager.saveName(name);

        // Save image
        if (isAvatarSelected && selectedAvatarResId != null) {
            // Save avatar resource ID as string
            profileManager.saveProfileImage("avatar:" + selectedAvatarResId);
        } else if (selectedImageUri != null) {
            // Copy image to internal storage
            String internalUri = ImageUtils.copyUriToInternalStorage(this, selectedImageUri);
            if (internalUri != null) {
                profileManager.saveProfileImage(internalUri);
            } else {
                Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Mark setup as done
        profileManager.setSetupDone(true);

        // Navigate to MainActivity
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Simple adapter for avatar grid
     */
    private static class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.ViewHolder> {
        
        private final java.util.List<Integer> avatars;
        private final OnAvatarClickListener listener;

        interface OnAvatarClickListener {
            void onAvatarClick(int avatarResId);
        }

        AvatarAdapter(java.util.List<Integer> avatars, OnAvatarClickListener listener) {
            this.avatars = avatars;
            this.listener = listener;
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            ImageView imageView = new ImageView(parent.getContext());
            int size = (int) (80 * parent.getContext().getResources().getDisplayMetrics().density);
            imageView.setLayoutParams(new RecyclerView.LayoutParams(size, size));
            imageView.setPadding(16, 16, 16, 16);
            imageView.setScaleType(ImageView.ScaleType.CENTER);
            return new ViewHolder(imageView);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            int avatarResId = avatars.get(position);
            holder.imageView.setImageResource(avatarResId);
            holder.imageView.setColorFilter(holder.imageView.getContext().getColor(R.color.matte_gold));
            holder.imageView.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                listener.onAvatarClick(avatarResId);
            });
        }

        @Override
        public int getItemCount() {
            return avatars.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            ViewHolder(ImageView imageView) {
                super(imageView);
                this.imageView = imageView;
            }
        }
    }
}
