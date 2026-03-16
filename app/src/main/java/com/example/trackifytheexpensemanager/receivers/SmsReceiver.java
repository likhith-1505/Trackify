package com.example.trackifytheexpensemanager.receivers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.telephony.SmsMessage;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.trackifytheexpensemanager.MainActivity;
import com.example.trackifytheexpensemanager.R;
import com.example.trackifytheexpensemanager.data.database.AppDatabase;
import com.example.trackifytheexpensemanager.data.model.Transaction;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SmsReceiver - Automatically detects bank transaction SMS and creates expenses
 * 
 * Features:
 * - Detects debit/payment SMS from major Indian banks
 * - Extracts amount using regex
 * - Auto-creates transaction in database
 * - Shows notification for confirmation
 * 
 * @author Trackify Team
 */
public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";
    private static final String CHANNEL_ID = "bank_sms_channel";
    private static final int NOTIFICATION_ID = 1001;
    private static final String PREF_SMS_TRACKING = "pref_sms_tracking";

    // Regex to extract amount from SMS
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
        "(?i)(?:rs\\.?|inr|₹)\\s*(\\d+(?:,\\d+)*(?:\\.\\d{2})?)",
        Pattern.CASE_INSENSITIVE
    );

    // Income keywords
    private static final String[] INCOME_KEYWORDS = {
        "credited", "received", "deposited", "added to a/c", "added to account",
        "credit", "refund", "cashback", "credited to"
    };

    // Expense keywords
    private static final String[] EXPENSE_KEYWORDS = {
        "debited", "paid", "sent", "spent", "withdrawn", "purchase",
        "transferred to", "debit", "payment", "debited from"
    };

    // Bank sender IDs to detect
    private static final String[] BANK_KEYWORDS = {
        "BANK", "HDFC", "SBI", "ICICI", "AXIS", "KOTAK", "PNB", "BOI", "BOB",
        "UNION", "CANARA", "INDIAN", "YES", "IDFC", "RBL", "PAYTM", "PHONEPE",
        "GPAY", "UPI", "IMPS", "NEFT", "RTGS"
    };

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        // Check if SMS tracking is enabled in preferences
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        boolean isSmsTrackingEnabled = prefs.getBoolean(PREF_SMS_TRACKING, false);
        
        if (!isSmsTrackingEnabled) {
            Log.d(TAG, "SMS tracking is disabled in settings");
            return;
        }
        
        if (intent.getAction() == null || !intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            return;
        }

        Bundle bundle = intent.getExtras();
        if (bundle == null) {
            return;
        }

        try {
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus == null || pdus.length == 0) {
                return;
            }

            // Process each SMS message
            for (Object pdu : pdus) {
                SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
                String sender = smsMessage.getOriginatingAddress();
                String messageBody = smsMessage.getMessageBody();

                Log.d(TAG, "SMS from: " + sender);
                Log.d(TAG, "Message: " + messageBody);

                // Check if sender is a bank
                if (isBankSms(sender, messageBody)) {
                    processTransactionSms(context, sender, messageBody);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing SMS", e);
        }
    }

    /**
     * Check if SMS is from a bank by checking sender and message content
     */
    private boolean isBankSms(String sender, String message) {
        if (sender == null || message == null) {
            return false;
        }

        String senderUpper = sender.toUpperCase();
        String messageUpper = message.toUpperCase();

        // Check if sender or message contains bank keywords
        for (String keyword : BANK_KEYWORDS) {
            if (senderUpper.contains(keyword) || messageUpper.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Extract transaction details and save to database
     */
    private void processTransactionSms(Context context, String sender, String message) {
        // Extract amount using regex
        Matcher matcher = AMOUNT_PATTERN.matcher(message);
        
        if (matcher.find()) {
            String amountStr = matcher.group(1);
            if (amountStr == null) {
                return;
            }

            // Remove commas and parse amount
            amountStr = amountStr.replace(",", "");
            
            try {
                double amount = Double.parseDouble(amountStr);
                
                if (amount > 0) {
                    // Determine transaction type (Income or Expense)
                    String transactionType = determineTransactionType(message);
                    
                    // Save transaction in background
                    PendingResult pendingResult = goAsync();
                    executorService.execute(() -> {
                        try {
                            saveTransaction(context, amount, message, sender, transactionType);
                            showNotification(context, amount, transactionType);
                        } finally {
                            pendingResult.finish();
                        }
                    });
                }
            } catch (NumberFormatException e) {
                Log.e(TAG, "Failed to parse amount: " + amountStr, e);
            }
        }
    }

    /**
     * Determine if transaction is Income or Expense based on keywords
     */
    private String determineTransactionType(String message) {
        String messageLower = message.toLowerCase();
        
        // Check for income keywords first
        for (String keyword : INCOME_KEYWORDS) {
            if (messageLower.contains(keyword)) {
                Log.d(TAG, "Income detected: keyword=" + keyword);
                return "Income";
            }
        }
        
        // Check for expense keywords
        for (String keyword : EXPENSE_KEYWORDS) {
            if (messageLower.contains(keyword)) {
                Log.d(TAG, "Expense detected: keyword=" + keyword);
                return "Expense";
            }
        }
        
        // Default to Expense if no clear indicator
        return "Expense";
    }

    /**
     * Save transaction to database
     */
    private void saveTransaction(Context context, double amount, String fullMessage, String sender, String transactionType) {
        try {
            AppDatabase db = AppDatabase.getInstance(context);
            
            // Use sender as note with "From" prefix
            String note = "From " + (sender != null ? sender : "Bank");
            
            // Determine category based on transaction type
            int categoryId = 1; // Default category
            
            // Create transaction
            Transaction transaction = new Transaction(
                amount,
                Calendar.getInstance().getTimeInMillis(),
                note,
                transactionType,
                categoryId,
                null,
                "Bank Message" // Payment method
            );
            
            long id = db.transactionDao().insert(transaction);
            Log.d(TAG, "Transaction saved: ID=" + id + ", Type=" + transactionType + ", Amount=₹" + amount);
            
        } catch (Exception e) {
            Log.e(TAG, "Failed to save transaction", e);
        }
    }

    /**
     * Show notification to user
     */
    private void showNotification(Context context, double amount, String transactionType) {
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        if (notificationManager == null) {
            return;
        }

        // Create notification channel (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Bank SMS Transactions",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications for auto-detected bank transactions");
            notificationManager.createNotificationChannel(channel);
        }

        // Create intent to open app
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_IMMUTABLE
        );

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(transactionType + " Added from SMS")
            .setContentText(String.format("₹%.2f recorded as %s", amount, transactionType))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }
}
