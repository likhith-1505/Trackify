package com.example.trackifytheexpensemanager.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * RecurringRule Entity - Represents recurring bills/income
 * 
 * Features:
 * - Auto-schedule transactions based on frequency
 * - Support for various recurrence patterns
 * - WorkManager integration ready
 * 
 * @author Trackify Team
 */
@Entity(
    tableName = "recurring_rules",
    foreignKeys = @ForeignKey(
        entity = Category.class,
        parentColumns = "id",
        childColumns = "category_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index(value = "category_id"),
        @Index(value = "next_run_date")
    }
)
public class RecurringRule {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "amount")
    private double amount;

    /**
     * Frequency: "Daily", "Weekly", "Monthly", "Yearly"
     */
    @ColumnInfo(name = "frequency")
    private String frequency;

    /**
     * Next scheduled run date in milliseconds
     */
    @ColumnInfo(name = "next_run_date")
    private long nextRunDate;

    /**
     * Type: "Income" or "Expense"
     */
    @ColumnInfo(name = "type")
    private String type;

    /**
     * Foreign key to Category
     */
    @ColumnInfo(name = "category_id")
    private int categoryId;

    @ColumnInfo(name = "note")
    private String note;

    /**
     * Is this rule active?
     */
    @ColumnInfo(name = "is_active")
    private boolean isActive;

    /**
     * Start date of the recurring rule
     */
    @ColumnInfo(name = "start_date")
    private long startDate;

    /**
     * End date (optional, null for indefinite)
     */
    @ColumnInfo(name = "end_date")
    private Long endDate;

    // Constructors
    public RecurringRule() {
    }

    @Ignore
    public RecurringRule(String title, double amount, String frequency, 
                        long nextRunDate, String type, int categoryId, 
                        String note, boolean isActive, long startDate, Long endDate) {
        this.title = title;
        this.amount = amount;
        this.frequency = frequency;
        this.nextRunDate = nextRunDate;
        this.type = type;
        this.categoryId = categoryId;
        this.note = note;
        this.isActive = isActive;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public long getNextRunDate() {
        return nextRunDate;
    }

    public void setNextRunDate(long nextRunDate) {
        this.nextRunDate = nextRunDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
    }

    public Long getEndDate() {
        return endDate;
    }

    public void setEndDate(Long endDate) {
        this.endDate = endDate;
    }
}
