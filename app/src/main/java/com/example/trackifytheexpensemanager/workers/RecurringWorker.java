package com.example.trackifytheexpensemanager.workers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.RecurringRule;
import com.example.trackifytheexpensemanager.data.model.Transaction;

import java.util.Calendar;
import java.util.List;

/**
 * RecurringWorker - Background worker to process recurring bills
 * 
 * Features:
 * - Checks for bills due today
 * - Auto-creates transactions
 * - Sends notifications to user
 * - Updates next run date
 * 
 * @author Trackify Team
 */
public class RecurringWorker extends Worker {

    private static final String CHANNEL_ID = "recurring_bills_channel";
    private static final String CHANNEL_NAME = "Recurring Bills";
    private static final int NOTIFICATION_ID = 1001;

    public RecurringWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Context context = getApplicationContext();
            AppDatabase database = AppDatabase.getInstance(context);
            
            // Get current time
            long currentTime = System.currentTimeMillis();
            
            // Fetch rules due for processing
            List<RecurringRule> dueRules = database.recurringRuleDao()
                .getRulesDueForProcessing(currentTime);
            
            if (dueRules.isEmpty()) {
                return Result.success();
            }
            
            int processedCount = 0;
            
            // Process each due rule
            for (RecurringRule rule : dueRules) {
                // Create transaction
                Transaction transaction = new Transaction();
                transaction.setAmount(rule.getAmount());
                transaction.setDate(currentTime);
                transaction.setNote(rule.getTitle() + " (Auto-generated)");
                transaction.setType(rule.getType());
                transaction.setCategoryId(rule.getCategoryId());
                transaction.setPaymentMethod("Auto");
                
                // Insert transaction
                database.transactionDao().insert(transaction);
                
                // Update next run date
                long nextRunDate = calculateNextRunDate(rule.getNextRunDate(), rule.getFrequency());
                rule.setNextRunDate(nextRunDate);
                database.recurringRuleDao().update(rule);
                
                processedCount++;
            }
            
            // Send notification
            if (processedCount > 0) {
                sendNotification(context, processedCount);
            }
            
            return Result.success();
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }

    /**
     * Calculate next run date based on frequency
     */
    private long calculateNextRunDate(long currentRunDate, String frequency) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(currentRunDate);
        
        switch (frequency) {
            case "Daily":
                calendar.add(Calendar.DAY_OF_YEAR, 1);
                break;
            case "Weekly":
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case "Monthly":
                calendar.add(Calendar.MONTH, 1);
                break;
            case "Yearly":
                calendar.add(Calendar.YEAR, 1);
                break;
            default:
                calendar.add(Calendar.MONTH, 1); // Default to monthly
        }
        
        return calendar.getTimeInMillis();
    }

    /**
     * Send notification to user about processed recurring bills
     */
    private void sendNotification(Context context, int count) {
        createNotificationChannel(context);
        
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        // Create intent for notification tap
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Build notification
        String title = "Recurring Bills Processed";
        String message = count + (count == 1 ? " bill has" : " bills have") + 
                        " been automatically added to your expenses.";
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(context.getResources().getColor(R.color.accent_gold));
        
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    /**
     * Create notification channel (required for Android 8.0+)
     */
    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for recurring bill processing");
            
            NotificationManager notificationManager = 
                context.getSystemService(NotificationManager.class);
            
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
