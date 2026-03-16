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
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.model.Category;
import com.example.trackifytheexpensemanager.databinding.DialogAddCategoryBinding;
import com.example.trackifytheexpensemanager.ui.home.HomeViewModel;
import com.example.trackifytheexpensemanager.utils.KeyboardUtils;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;

import java.util.Arrays;
import java.util.List;

/**
 * AddCategoryDialog - Bottom sheet for creating/editing categories
 * 
 * @author Trackify Team
 */
public class AddCategoryDialog extends BottomSheetDialogFragment {

    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_ICON = "category_icon";
    private static final String ARG_CATEGORY_COLOR = "category_color";
    private static final String ARG_BUDGET_LIMIT = "budget_limit";

    private DialogAddCategoryBinding binding;
    private HomeViewModel viewModel;
    private IconAdapter iconAdapter;
    private String selectedIcon = "🍔"; // Default icon
    private boolean isEditMode = false;
    private int editCategoryId = -1;

    // Available category icons
    private final List<String> availableIcons = Arrays.asList(
        "🍔", "🍕", "☕", "🚗", "🏠", "💡", "🎮", "📱", "👕", "🎬",
        "📚", "💊", "✈️", "🎁", "🐕", "💼", "🏋️", "🎵", "🛒", "💰",
        "📝", "🔧", "🎨", "🏥", "⚽", "🍎", "🚌", "💳", "🎓", "🌟"
    );

    public static AddCategoryDialog newInstance() {
        return new AddCategoryDialog();
    }

    public static AddCategoryDialog newInstance(Category category) {
        AddCategoryDialog dialog = new AddCategoryDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, category.getId());
        args.putString(ARG_CATEGORY_NAME, category.getName());
        args.putString(ARG_CATEGORY_ICON, category.getIconName());
        args.putString(ARG_CATEGORY_COLOR, category.getColor());
        args.putDouble(ARG_BUDGET_LIMIT, category.getBudgetLimit());
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new BottomSheetDialog(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogAddCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);

        setupIconGrid();
        loadCategoryData();
        setupListeners();
    }

    private void setupIconGrid() {
        iconAdapter = new IconAdapter(availableIcons, icon -> {
            selectedIcon = icon;
        });
        binding.rvIcons.setLayoutManager(new GridLayoutManager(requireContext(), 6));
        binding.rvIcons.setAdapter(iconAdapter);
    }

    private void loadCategoryData() {
        if (getArguments() != null && getArguments().containsKey(ARG_CATEGORY_ID)) {
            isEditMode = true;
            editCategoryId = getArguments().getInt(ARG_CATEGORY_ID);
            
            binding.tvDialogTitle.setText("Edit Category");
            binding.etCategoryName.setText(getArguments().getString(ARG_CATEGORY_NAME));
            selectedIcon = getArguments().getString(ARG_CATEGORY_ICON, "🍔");
            
            double budgetLimit = getArguments().getDouble(ARG_BUDGET_LIMIT, 0.0);
            if (budgetLimit > 0) {
                binding.etBudgetLimit.setText(String.valueOf((int) budgetLimit));
            }
            
            // Pre-select the icon
            iconAdapter.setSelectedIcon(selectedIcon);
        } else {
            binding.tvDialogTitle.setText("Add Category");
        }
    }

    private void setupListeners() {
        binding.btnCancel.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            KeyboardUtils.hideKeyboard(v);
            dismiss();
        });
        binding.btnSave.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            KeyboardUtils.hideKeyboard(v);
            saveCategory();
        });
    }

    private void saveCategory() {
        String name = binding.etCategoryName.getText().toString().trim();
        
        if (TextUtils.isEmpty(name)) {
            binding.tilCategoryName.setError("Please enter category name");
            return;
        }
        
        binding.tilCategoryName.setError(null);
        
        // Parse budget limit
        double budgetLimit = 0.0;
        String budgetText = binding.etBudgetLimit.getText().toString().trim();
        if (!TextUtils.isEmpty(budgetText)) {
            try {
                budgetLimit = Double.parseDouble(budgetText);
            } catch (NumberFormatException e) {
                binding.tilBudgetLimit.setError("Invalid amount");
                return;
            }
        }
        
        binding.tilBudgetLimit.setError(null);
        
        // Create or update category
        Category category;
        if (isEditMode) {
            // Update existing category
            String color = getArguments().getString(ARG_CATEGORY_COLOR, "#F2C94C");
            String type = getArguments().getString("type", "Expense");
            category = new Category(name, selectedIcon, color, type, null);
            category.setId(editCategoryId);
            category.setBudgetLimit(budgetLimit);
            viewModel.updateCategory(category);
            Toast.makeText(requireContext(), "Category updated", Toast.LENGTH_SHORT).show();
        } else {
            // Create new category with random color
            String[] colors = {"#F2C94C", "#00E676", "#FF5252", "#2196F3", "#9C27B0", "#FF9800"};
            String randomColor = colors[(int) (Math.random() * colors.length)];
            category = new Category(name, selectedIcon, randomColor, "Expense", null);
            category.setBudgetLimit(budgetLimit);
            viewModel.insertCategory(category, null);
            Toast.makeText(requireContext(), "Category created", Toast.LENGTH_SHORT).show();
        }
        
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /**
     * Icon Adapter for RecyclerView
     */
    private static class IconAdapter extends RecyclerView.Adapter<IconAdapter.IconViewHolder> {

        private final List<String> icons;
        private final OnIconClickListener listener;
        private String selectedIcon;

        interface OnIconClickListener {
            void onIconClick(String icon);
        }

        IconAdapter(List<String> icons, OnIconClickListener listener) {
            this.icons = icons;
            this.listener = listener;
            this.selectedIcon = icons.get(0); // Default to first icon
        }

        void setSelectedIcon(String icon) {
            this.selectedIcon = icon;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public IconViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_icon, parent, false);
            return new IconViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull IconViewHolder holder, int position) {
            holder.bind(icons.get(position));
        }

        @Override
        public int getItemCount() {
            return icons.size();
        }

        class IconViewHolder extends RecyclerView.ViewHolder {
            private final MaterialCardView cardIcon;
            private final android.widget.TextView tvIcon;

            IconViewHolder(@NonNull View itemView) {
                super(itemView);
                cardIcon = itemView.findViewById(R.id.card_icon);
                tvIcon = itemView.findViewById(R.id.tv_icon);
            }

            void bind(String icon) {
                tvIcon.setText(icon);
                
                // Highlight selected icon
                if (icon.equals(selectedIcon)) {
                    cardIcon.setStrokeColor(itemView.getContext().getColor(R.color.matte_gold));
                    cardIcon.setStrokeWidth(4);
                } else {
                    cardIcon.setStrokeColor(android.graphics.Color.TRANSPARENT);
                    cardIcon.setStrokeWidth(0);
                }
                
                itemView.setOnClickListener(v -> {
                    String oldSelected = selectedIcon;
                    selectedIcon = icon;
                    listener.onIconClick(icon);
                    
                    // Refresh both old and new selections
                    notifyItemChanged(icons.indexOf(oldSelected));
                    notifyItemChanged(icons.indexOf(selectedIcon));
                });
            }
        }
    }
}
