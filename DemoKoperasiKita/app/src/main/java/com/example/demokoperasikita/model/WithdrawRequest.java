package com.example.demokoperasikita.model;

public class WithdrawRequest {
    private String id;
    private String userId;
    private String userName;
    private double amount;
    private String bankName;
    private String accountNumber;
    private String status; // "MENUNGGU", "DISETUJUI", "DITOLAK"
    private long timestamp;

    public WithdrawRequest() {}

    public WithdrawRequest(String id, String userId, String userName, double amount, String bankName, String accountNumber, String status, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.amount = amount;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public double getAmount() { return amount; }
    public String getBankName() { return bankName; }
    public String getAccountNumber() { return accountNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTimestamp() { return timestamp; }
}
