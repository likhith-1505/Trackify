package com.example.trackifytheexpensemanager.utils;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/**
 * KeyboardUtils - Helper for keyboard management
 * 
 * Provides utilities to show/hide the soft keyboard
 * 
 * @author Trackify Team
 */
public class KeyboardUtils {

    /**
     * Hide the soft keyboard
     * 
     * @param view The view to hide keyboard from
     */
    public static void hideKeyboard(View view) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) view.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    /**
     * Hide the soft keyboard from activity
     * 
     * @param activity The activity to hide keyboard from
     */
    public static void hideKeyboard(Activity activity) {
        if (activity != null && activity.getCurrentFocus() != null) {
            hideKeyboard(activity.getCurrentFocus());
        }
    }

    /**
     * Show the soft keyboard
     * 
     * @param view The view to show keyboard for
     */
    public static void showKeyboard(View view) {
        if (view != null) {
            view.requestFocus();
            InputMethodManager imm = (InputMethodManager) view.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
            }
        }
    }
}
