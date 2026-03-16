package com.example.trackifytheexpensemanager;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.trackifytheexpensemanager.workers.SavingsReminderWorker;

import java.util.concurrent.TimeUnit;

/**
 * Application class for Trackify
 * Handles app-wide initialization:
 * - Notification channels
 * - WorkManager scheduling for savings reminders
 * 
 * @author Trackify Team
 */
public class MyApplication extends Application {

    public static final String CHANNEL_SAVINGS_REMINDERS = "savings_reminders";
    public static final String WORK_SAVINGS_REMINDER = "savings_reminder_daily";

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Create notification channels
        createNotificationChannels();
        
        // Schedule daily savings reminder worker
        scheduleSavingsReminderWorker();
    }

    /**
     * Creates notification channels for Android O and above
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            
            // Savings Reminders Channel
            NotificationChannel savingsChannel = new NotificationChannel(
                CHANNEL_SAVINGS_REMINDERS,
                "Savings Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            savingsChannel.setDescription("Notifications to remind you to save for your goals");
            savingsChannel.enableVibration(true);
            savingsChannel.setShowBadge(true);
            
            manager.createNotificationChannel(savingsChannel);
        }
    }

    /**
     * Schedules a daily worker to check for savings goals needing reminders
     * Runs once every 24 hours at the same time
     */
    private void scheduleSavingsReminderWorker() {
        // Constraints: Run only when battery is not low
        Constraints constraints = new Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build();

        // Create periodic work request - runs every 24 hours
        PeriodicWorkRequest savingsReminderWork = new PeriodicWorkRequest.Builder(
                SavingsReminderWorker.class,
                1, TimeUnit.DAYS  // Repeat every 1 day
            )
            .setConstraints(constraints)
            .addTag("savings_reminders")
            .build();

        // Enqueue with KEEP policy - preserves existing work if already scheduled
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WORK_SAVINGS_REMINDER,
            ExistingPeriodicWorkPolicy.KEEP,
            savingsReminderWork
        );
    }
}
