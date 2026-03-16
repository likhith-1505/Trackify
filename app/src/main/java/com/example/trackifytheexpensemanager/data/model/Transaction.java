package com.example.trackifytheexpensemanager.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Transaction Entity - Represents financial transactions
 * 
 * Features:
 * - Foreign key relation to Category
 * - Receipt attachment support
 * - Date-based indexing for fast queries
 * 
 * @author Trackify Team
 */
@Entity(
    tableName = "transactions",
    foreignKeys = @ForeignKey(
        entity = Category.class,
        parentColumns = "id",
        childColumns = "category_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index(value = "category_id"),
        @Index(value = "date"),
        @Index(value = "type")
    }
)
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "amount")
    private double amount;

    /**
     * Transaction date in milliseconds (epoch time)
     */
    @ColumnInfo(name = "date")
    private long date;

    @ColumnInfo(name = "note")
    private String note;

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

    /**
     * Path to receipt/attachment photo
     */
    @ColumnInfo(name = "attachment_path")
    private String attachmentPath;

    /**
     * Payment method (Cash, UPI, Card, etc.)
     */
    @ColumnInfo(name = "payment_method")
    private String paymentMethod;

    // Constructors
    public Transaction() {
    }

    @Ignore
    public Transaction(double amount, long date, String note, String type, 
                      int categoryId, String attachmentPath, String paymentMethod) {
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.type = type;
        this.categoryId = categoryId;
        this.attachmentPath = attachmentPath;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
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

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Check if transaction has an attachment
     */
    public boolean hasAttachment() {
        return attachmentPath != null && !attachmentPath.isEmpty();
    }
}
