package com.example.trackifytheexpensemanager.utils;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BillParser - Smart bill/receipt parsing with weighted scoring
 * 
 * Uses a confidence scoring system to identify the actual Grand Total
 * from OCR text by analyzing context, keywords, and number patterns.
 * 
 * @author Trackify Team
 */
public class BillParser {

    private static final String TAG = "BillParser";

    /**
     * Candidate class to hold amount and its confidence score
     */
    private static class Candidate {
        double amount;
        int score;
        String sourceLine;

        Candidate(double amount, int score, String sourceLine) {
            this.amount = amount;
            this.score = score;
            this.sourceLine = sourceLine;
        }
    }

    /**
     * Parse the best amount from raw OCR text using weighted scoring
     * 
     * @param rawText Raw OCR text from receipt/bill
     * @return Best detected amount, or 0.0 if not found
     */
    public static double parseBestAmount(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            Log.w(TAG, "Empty OCR text provided");
            return 0.0;
        }

        Log.d(TAG, "Parsing bill with weighted scoring...");
        Log.d(TAG, "Raw text: " + rawText);

        // Pre-processing: Clean OCR noise
        String cleanedText = preprocessText(rawText);
        
        // Split into lines for context analysis
        String[] lines = cleanedText.split("\\r?\\n");
        
        List<Candidate> candidates = new ArrayList<>();
        
        // Pattern to match currency amounts
        // Matches: ₹300, Rs 500, 7.00, 1,234.56
        Pattern amountPattern = Pattern.compile("[₹Rs\\s]?\\s?(\\d{1,3}(?:,\\d{3})*(?:[\\.,]\\d{1,2})?)");
        
        // Analyze each line
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            
            String lowerLine = line.toLowerCase();
            Matcher matcher = amountPattern.matcher(line);
            
            while (matcher.find()) {
                String amountStr = matcher.group(1).replace(",", "").replace(".", ".");
                
                try {
                    double amount = Double.parseDouble(amountStr);
                    
                    // Calculate confidence score for this candidate
                    int score = calculateScore(amount, line, lowerLine);
                    
                    if (score > -200) { // Don't add extremely low-scoring candidates
                        Candidate candidate = new Candidate(amount, score, line);
                        candidates.add(candidate);
                        Log.d(TAG, String.format("Candidate: %.2f | Score: %d | Line: %s", 
                            amount, score, line.trim()));
                    }
                    
                } catch (NumberFormatException e) {
                    Log.d(TAG, "Failed to parse: " + amountStr);
                }
            }
        }
        
        if (candidates.isEmpty()) {
            Log.w(TAG, "No candidates found");
            return 0.0;
        }
        
        // Sort by score (highest first)
        Collections.sort(candidates, new Comparator<Candidate>() {
            @Override
            public int compare(Candidate c1, Candidate c2) {
                return Integer.compare(c2.score, c1.score);
            }
        });
        
        // Get best candidate
        Candidate best = candidates.get(0);
        
        if (best.score < 0) {
            Log.w(TAG, "Best candidate has negative score, rejecting");
            return 0.0;
        }
        
        Log.d(TAG, String.format("WINNER: %.2f with score %d from line: %s", 
            best.amount, best.score, best.sourceLine.trim()));
        
        return best.amount;
    }

    /**
     * Pre-process text to clean OCR noise
     */
    private static String preprocessText(String text) {
        // Replace common OCR mistakes
        // 'O' (letter O) mistaken for '0' in numbers
        String cleaned = text.replaceAll("([0-9])O([0-9])", "$10$2");
        cleaned = cleaned.replaceAll("O([0-9]{2})", "0$1");
        
        return cleaned;
    }

    /**
     * Calculate confidence score for a candidate amount
     * 
     * Scoring Rules:
     * - Base: +10
     * - Currency symbol (₹, Rs, INR): +50
     * - Total keywords: +100
     * - Tax/GST keywords: -20
     * - Year range (2000-2030): -100
     * - Large number (>100,000): -50
     * - Decimal format (.00): +5
     */
    private static int calculateScore(double amount, String line, String lowerLine) {
        int score = 10; // Base score
        
        // Currency Symbol Bonus
        if (line.contains("₹") || lowerLine.contains("rs") || 
            lowerLine.contains("inr") || line.matches(".*Rs\\s.*")) {
            score += 50;
            Log.d(TAG, "  +50: Currency symbol");
        }
        
        // Keyword Bonus (Total, Net, Payable, Grand, Amount Due)
        if (lowerLine.contains("total") || lowerLine.contains("net") || 
            lowerLine.contains("payable") || lowerLine.contains("grand") ||
            lowerLine.contains("amount due") || lowerLine.contains("balance")) {
            score += 100;
            Log.d(TAG, "  +100: Total keyword");
        }
        
        // Negative Keywords Penalty (Tax, GST, Discount, Subtotal)
        if (lowerLine.contains("tax") || lowerLine.contains("gst") || 
            lowerLine.contains("cgst") || lowerLine.contains("sgst") ||
            lowerLine.contains("igst") || lowerLine.contains("discount") ||
            lowerLine.contains("subtotal") || lowerLine.contains("sub total")) {
            score -= 20;
            Log.d(TAG, "  -20: Negative keyword");
        }
        
        // Year Penalty (2000-2030)
        if (amount >= 2000 && amount <= 2030 && amount == (int)amount) {
            score -= 100;
            Log.d(TAG, "  -100: Likely a year");
        }
        
        // Phone Number / Order ID Penalty
        if (amount > 100000) {
            score -= 50;
            Log.d(TAG, "  -50: Very large number (likely ID)");
        }
        
        // Decimal Format Bonus (.00 or .50 style)
        String amountStr = String.format("%.2f", amount);
        if (amountStr.matches(".*\\.[0-9]{2}$")) {
            score += 5;
            Log.d(TAG, "  +5: Proper decimal format");
        }
        
        // Very small amount penalty (< 1)
        if (amount < 1) {
            score -= 30;
            Log.d(TAG, "  -30: Very small amount");
        }
        
        // Reasonable range bonus (10-50000)
        if (amount >= 10 && amount <= 50000) {
            score += 10;
            Log.d(TAG, "  +10: Reasonable price range");
        }
        
        return score;
    }

    /**
     * Legacy method for backward compatibility
     * Delegates to parseBestAmount
     */
    public static double parseTotalAmount(String rawText) {
        return parseBestAmount(rawText);
    }
}
