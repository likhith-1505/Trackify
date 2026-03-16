package com.example.trackifytheexpensemanager.data.model;

/**
 * DashboardStats - POJO for dashboard statistics
 * 
 * @author Trackify Team
 */
public class DashboardStats {
    
    private double totalIncome;
    private double totalExpense;
    private double balance;
    private int transactionCount;
    private double averageExpense;
    
    public DashboardStats() {
    }
    
    public DashboardStats(double totalIncome, double totalExpense, double balance, 
                         int transactionCount, double averageExpense) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.transactionCount = transactionCount;
        this.averageExpense = averageExpense;
    }
    
    // Getters and Setters
    public double getTotalIncome() {
        return totalIncome;
    }
    
    public void setTotalIncome(double totalIncome) {
        this.totalIncome = totalIncome;
    }
    
    public double getTotalExpense() {
        return totalExpense;
    }
    
    public void setTotalExpense(double totalExpense) {
        this.totalExpense = totalExpense;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public int getTransactionCount() {
        return transactionCount;
    }
    
    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }
    
    public double getAverageExpense() {
        return averageExpense;
    }
    
    public void setAverageExpense(double averageExpense) {
        this.averageExpense = averageExpense;
    }
}
