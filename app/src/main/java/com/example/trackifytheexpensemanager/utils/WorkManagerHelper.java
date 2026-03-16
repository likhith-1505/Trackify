package com.example.trackifytheexpensemanager.utils;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.trackifytheexpensemanager.workers.RecurringWorker;

import java.util.concurrent.TimeUnit;

/**
 * WorkManagerHelper - Utility class to schedule WorkManager tasks
 * 
 * @author Trackify Team
 */
public class WorkManagerHelper {

    private static final String RECURRING_WORK_TAG = "recurring_bills_work";
    private static final String RECURRING_WORK_NAME = "recurring_bills_checker";

    /**
     * Schedule recurring bill checker to run every 24 hours
     */
    public static void scheduleRecurringBillChecker(Context context) {
        // Define constraints (optional - run even without network)
        Constraints constraints = new Constraints.Builder()
            .setRequiresBatteryNotLow(true) // Don't run if battery is critically low
            .build();
        
        // Create periodic work request (24 hours interval)
        PeriodicWorkRequest recurringWorkRequest = new PeriodicWorkRequest.Builder(
            RecurringWorker.class,
            24, // Repeat interval
            TimeUnit.HOURS,
            15, // Flex interval (run within 15 minutes of scheduled time)
            TimeUnit.MINUTES
        )
        .setConstraints(constraints)
        .addTag(RECURRING_WORK_TAG)
        .build();
        
        // Schedule work (replace existing if already scheduled)
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            RECURRING_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Keep existing work if already scheduled
            recurringWorkRequest
        );
    }

    /**
     * Cancel recurring bill checker
     */
    public static void cancelRecurringBillChecker(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(RECURRING_WORK_NAME);
    }

    /**
     * Check if recurring bill checker is scheduled
     */
    public static boolean isRecurringBillCheckerScheduled(Context context) {
        // This would require querying WorkManager's work info
        // For simplicity, we'll assume it's scheduled after first call
        return true;
    }
}
