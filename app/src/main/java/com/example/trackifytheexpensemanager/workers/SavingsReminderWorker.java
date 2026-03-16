package com.example.trackifytheexpensemanager.workers;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.MyApplication;
import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.dao.SavingGoalDao;
import com.example.trackifytheexpensemanager.data.model.SavingGoal;
import com.example.trackifytheexpensemanager.utils.SavingsHelper;

import java.util.List;

/**
 * Background worker that checks for savings goals needing reminders
 * Runs daily to:
 * 1. Query goals with due reminders (reminderFrequency != NEVER && nextReminderTimestamp <= now)
 * 2. Send motivational notifications for each goal
 * 3. Reschedule next reminder by updating nextReminderTimestamp
 * 
 * @author Trackify Team
 */
public class SavingsReminderWorker extends Worker {

    private final Context context;
    private final SavingGoalDao savingGoalDao;

    public SavingsReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        this.context = context;
        this.savingGoalDao = AppDatabase.getInstance(context).savingGoalDao();
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            // Get current timestamp in milliseconds
            long currentTime = System.currentTimeMillis();

            // Query all savings goals
            List<SavingGoal> allGoals = savingGoalDao.getAllGoalsSync();

            int notificationsSent = 0;

            // Process each goal
            for (SavingGoal goal : allGoals) {
                // Skip goals without reminders
                if (SavingsHelper.REMINDER_NEVER.equals(goal.getReminderFrequency())) {
                    continue;
                }

                // Skip goals that are already completed
                if (goal.isCompleted()) {
                    continue;
                }

                // Check if reminder is due
                if (goal.getNextReminderTimestamp() <= currentTime) {
                    // Send notification
                    sendReminderNotification(goal, notificationsSent);
                    notificationsSent++;

                    // Reschedule next reminder
                    long nextReminderTime = SavingsHelper.calculateNextReminder(
                        goal.getReminderFrequency(),
                        currentTime
                    );
                    goal.setNextReminderTimestamp(nextReminderTime);

                    // Update goal in database
                    savingGoalDao.update(goal);
                }
            }

            // Return success
            return Result.success();

        } catch (Exception e) {
            e.printStackTrace();
            // Retry on failure
            return Result.retry();
        }
    }

    /**
     * Sends a notification for a savings goal reminder
     * 
     * @param goal The savings goal to remind about
     * @param notificationId Unique ID for the notification
     */
    private void sendReminderNotification(SavingGoal goal, int notificationId) {
        // Create intent to open MainActivity when notification is tapped
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("open_fragment", "savings"); // Signal to open savings tab

        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        // Get motivation text or use default
        String motivationText = goal.getMotivationText();
        if (motivationText == null || motivationText.isEmpty()) {
            motivationText = "Keep going! Every rupee saved brings you closer to your dream! 💪";
        }

        // Calculate progress percentage
        int progressPercent = goal.getProgressPercentage();
        String progressText = "You're " + progressPercent + "% there!";

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context,
                MyApplication.CHANNEL_SAVINGS_REMINDERS
            )
            .setSmallIcon(R.drawable.ic_savings) // Use savings icon
            .setContentTitle("💰 Time to save for " + goal.getName() + "!")
            .setContentText(motivationText)
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(motivationText + "\n\n" + progressText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Remove notification when tapped
            .setVibrate(new long[]{0, 300, 100, 300}) // Vibration pattern
            .setColor(context.getResources().getColor(R.color.matte_gold, null));

        // Send notification
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        // Use goal ID as notification ID to avoid duplicates
        notificationManager.notify(1000 + (int) goal.getId(), builder.build());
    }
}
