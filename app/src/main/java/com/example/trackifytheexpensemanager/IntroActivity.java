package com.example.trackifytheexpensemanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.trackifytheexpensemanager.databinding.ActivityIntroBinding;
import com.example.trackifytheexpensemanager.ui.adapter.IntroAdapter;
import com.example.trackifytheexpensemanager.utils.PrefManager;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * IntroActivity - Premium Onboarding Experience
 * 
 * Features:
 * - 4-slide tutorial (Overview, Automation, Smart Scan, Team)
 * - ViewPager2 with smooth slide transitions
 * - Tab indicators
 * - Skip and Next/Get Started buttons
 * - Premium Neo-Glass design
 * 
 * @author Trackify Team
 */
public class IntroActivity extends AppCompatActivity {

    private static final int TOTAL_SLIDES = 4;
    private static final int LAST_SLIDE_INDEX = TOTAL_SLIDES - 1;

    private ActivityIntroBinding binding;
    private PrefManager prefManager;
    private IntroAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIntroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize PrefManager
        prefManager = new PrefManager(this);

        // Setup ViewPager
        setupViewPager();
        
        // Setup listeners
        setupListeners();
    }

    private void setupViewPager() {
        adapter = new IntroAdapter();
        binding.viewPager.setAdapter(adapter);

        // Link TabLayout with ViewPager2
        new TabLayoutMediator(binding.tabIndicator, binding.viewPager,
                (tab, position) -> {
                    // Just create empty tabs - styling handled by tab_selector
                }
        ).attach();

        // Update button text based on current page
        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateButtonText(position);
            }
        });
    }

    private void setupListeners() {
        // Skip button - go directly to MainActivity
        binding.btnSkip.setOnClickListener(v -> finishIntro());

        // Next/Get Started button
        binding.btnNext.setOnClickListener(v -> {
            int currentItem = binding.viewPager.getCurrentItem();
            
            if (currentItem < LAST_SLIDE_INDEX) {
                // Navigate to next slide
                binding.viewPager.setCurrentItem(currentItem + 1);
            } else {
                // Last slide - finish intro
                finishIntro();
            }
        });
    }

    private void updateButtonText(int position) {
        if (position == LAST_SLIDE_INDEX) {
            binding.btnNext.setText("Get Started");
            binding.btnSkip.setVisibility(View.GONE);
        } else {
            binding.btnNext.setText("Next");
            binding.btnSkip.setVisibility(View.VISIBLE);
        }
    }

    private void finishIntro() {
        // Mark first launch as complete
        prefManager.setFirstTimeLaunch(false);

        // Navigate to ProfileSetupActivity
        Intent intent = new Intent(IntroActivity.this, ProfileSetupActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
