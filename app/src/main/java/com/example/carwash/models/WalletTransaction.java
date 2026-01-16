package com.example.carwash.models;

import com.google.firebase.Timestamp;

public class WalletTransaction {
    private String transactionId;
    private String walletId;
    private String bookingId;
    private double amount;
    private String type; // recharge, payment, refund
    private String description;
    private Timestamp transactionDate;

    public WalletTransaction() {}

    public WalletTransaction(String walletId, double amount, String type, String description) {
        this.walletId = walletId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.transactionDate = Timestamp.now();
    }

    // Getters and Setters
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Timestamp getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Timestamp transactionDate) { this.transactionDate = transactionDate; }

    @Override
    public String toString() {
        return "Transaction{" +
                "type='" + type + '\'' +
                ", amount=" + amount +
                '}';
    }
}
