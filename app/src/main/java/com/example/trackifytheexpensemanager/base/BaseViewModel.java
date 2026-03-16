package com.example.trackifytheexpensemanager.base;

import androidx.lifecycle.ViewModel;

/**
 * BaseViewModel - Foundation for all ViewModels in Trackify
 * 
 * Provides common functionality across all ViewModels:
 * - Resource management
 * - Common operations
 * - Error handling patterns
 * 
 * @author Trackify Team
 */
public abstract class BaseViewModel extends ViewModel {

    /**
     * Called when ViewModel is cleared
     * Override to cleanup resources
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        // Cleanup resources, cancel jobs, etc.
    }
}
