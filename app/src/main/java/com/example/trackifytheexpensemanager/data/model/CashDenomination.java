package com.example.trackifytheexpensemanager.data.model;

/**
 * CashDenomination - Model for Indian currency notes
 */
public class CashDenomination {
    private final int value;
    private int count;
    private final String color;

    public CashDenomination(int value, String color) {
        this.value = value;
        this.count = 0;
        this.color = color;
    }

    public int getValue() {
        return value;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = Math.max(0, count);
    }

    public void increment() {
        count++;
    }

    public void decrement() {
        if (count > 0) {
            count--;
        }
    }

    public int getSubtotal() {
        return value * count;
    }

    public String getColor() {
        return color;
    }

    public String getDisplayValue() {
        return "₹" + value;
    }
}
