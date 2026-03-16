package com.example.trackifytheexpensemanager.ui.stats;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.trackifytheexpensemanager.databinding.FragmentStatsBinding;
import com.example.trackifytheexpensemanager.utils.CurrencyUtils;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * StatsFragment - Analytics dashboard with charts
 * 
 * Features:
 * - Donut PieChart with exploded slices
 * - Floating BarChart with rounded corners
 * - Category breakdown
 * 
 * @author Trackify Team
 */
public class StatsFragment extends Fragment {

    private FragmentStatsBinding binding;
    private StatsViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);
        
        setupPieChart();
        setupBarChart();
        observeData();
    }

    /**
     * Setup Donut PieChart with premium styling
     */
    private void setupPieChart() {
        PieChart pieChart = binding.pieChart;
        
        // Disable description and legend
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        
        // Make it a donut (50% hole radius)
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(50f);
        pieChart.setTransparentCircleRadius(55f);
        
        // Center text inside donut hole
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Total\nSpend");
        pieChart.setCenterTextSize(16f);
        pieChart.setCenterTextColor(Color.parseColor("#FFFFFF"));
        pieChart.setCenterTextTypeface(Typeface.DEFAULT_BOLD);
        
        // Hole color (transparent to show background)
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(Color.TRANSPARENT);
        
        // Remove entry labels on slices
        pieChart.setDrawEntryLabels(false);
        
        // Enable rotation
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        
        // Remove border around chart
        pieChart.setDrawMarkers(false);
        
        // Set initial rotation
        pieChart.setRotationAngle(0);
        
        // Animation
        pieChart.animateY(1000, Easing.EaseInOutQuad);
    }

    /**
     * Setup BarChart with floating bars (no grid lines)
     */
    private void setupBarChart() {
        BarChart barChart = binding.barChart;
        
        // Disable description
        barChart.getDescription().setEnabled(false);
        
        // Disable legend
        barChart.getLegend().setEnabled(false);
        
        // Remove all grid lines for clean "floating bars" look
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setDrawGridLines(false);
        
        // Hide right axis
        barChart.getAxisRight().setEnabled(false);
        
        // Configure X axis (bottom)
        barChart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setTextColor(Color.parseColor("#B0B3B8"));
        barChart.getXAxis().setTextSize(10f);
        barChart.getXAxis().setDrawAxisLine(false);
        barChart.getXAxis().setGranularity(1f);
        
        // Configure left axis
        barChart.getAxisLeft().setTextColor(Color.parseColor("#B0B3B8"));
        barChart.getAxisLeft().setTextSize(10f);
        barChart.getAxisLeft().setDrawAxisLine(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        
        // Remove extra spacing
        barChart.setExtraOffsets(0, 0, 0, 10);
        
        // Disable touch interactions for cleaner look
        barChart.setTouchEnabled(false);
        barChart.setScaleEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setDoubleTapToZoomEnabled(false);
        
        // Animation
        barChart.animateY(1000, Easing.EaseInOutQuad);
    }

    private void observeData() {
        // Observe category breakdown for PieChart
        viewModel.getCategoryBreakdown().observe(getViewLifecycleOwner(), categoryExpenses -> {
            if (categoryExpenses != null && !categoryExpenses.isEmpty()) {
                // Show charts, hide empty state
                binding.chartsContainer.setVisibility(View.VISIBLE);
                binding.statsEmptyState.getRoot().setVisibility(View.GONE);
                updatePieChart(categoryExpenses);
            } else {
                // Show empty state, hide charts
                binding.chartsContainer.setVisibility(View.GONE);
                binding.statsEmptyState.getRoot().setVisibility(View.VISIBLE);
                
                // Update empty state message for stats context
                View emptyStateRoot = binding.statsEmptyState.getRoot();
                android.widget.TextView tvEmptyMessage = emptyStateRoot.findViewById(
                    com.example.trackifytheexpensemanager.R.id.tvEmptyMessage);
                android.widget.TextView tvEmptySubMessage = emptyStateRoot.findViewById(
                    com.example.trackifytheexpensemanager.R.id.tvEmptySubMessage);
                
                if (tvEmptyMessage != null) {
                    tvEmptyMessage.setText("Not enough data for insights");
                }
                if (tvEmptySubMessage != null) {
                    tvEmptySubMessage.setText("Add some transactions to see analytics");
                }
            }
        });
        
        // Observe weekly data for BarChart
        viewModel.getWeeklyExpenses().observe(getViewLifecycleOwner(), weeklyData -> {
            if (weeklyData != null && !weeklyData.isEmpty()) {
                updateBarChart(weeklyData);
            }
        });
    }

    /**
     * Update PieChart with category data
     */
    private void updatePieChart(List<com.example.trackifytheexpensemanager.data.dao.DashboardDao.CategoryExpense> categories) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        
        for (com.example.trackifytheexpensemanager.data.dao.DashboardDao.CategoryExpense category : categories) {
            entries.add(new PieEntry((float) category.total, category.categoryName));
            
            // Parse category color
            try {
                colors.add(Color.parseColor(category.categoryColor));
            } catch (Exception e) {
                colors.add(Color.parseColor("#F2C94C")); // Default gold
            }
        }
        
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        
        // 2dp space between slices (exploded view)
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(5f);
        
        // Value text styling
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTypeface(Typeface.DEFAULT_BOLD);
        
        // Format values as currency
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return CurrencyUtils.formatCompact(value);
            }
        });
        
        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);
        binding.pieChart.invalidate();
    }

    /**
     * Update BarChart with weekly expense data
     */
    private void updateBarChart(List<StatsViewModel.DailyExpense> weeklyData) {
        List<BarEntry> entries = new ArrayList<>();
        final List<String> labels = new ArrayList<>();
        
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        
        for (int i = 0; i < weeklyData.size(); i++) {
            StatsViewModel.DailyExpense daily = weeklyData.get(i);
            entries.add(new BarEntry(i, (float) daily.amount));
            
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(daily.date);
            labels.add(dayFormat.format(cal.getTime()));
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setColor(Color.parseColor("#F2C94C")); // Gold bars
        dataSet.setValueTextColor(Color.parseColor("#FFFFFF"));
        dataSet.setValueTextSize(10f);
        
        // Format values as currency
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0) return "";
                return CurrencyUtils.formatCompact(value);
            }
        });
        
        // Set custom X-axis labels
        binding.barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return labels.get(index);
                }
                return "";
            }
        });
        
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);
        
        binding.barChart.setData(data);
        binding.barChart.setFitBars(true);
        binding.barChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
