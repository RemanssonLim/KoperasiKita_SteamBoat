package com.example.demokoperasikita.model;

public class ResignRequest {
    private String id;
    private String userId;
    private String userName;
    private int penaltyPercentage; // 30% or 0%
    private double depositRefund;
    private double simpananWajibRefund;
    private double totalRefund;
    private String status; // "MENUNGGU", "DISETUJUI", "DITOLAK"
    private long timestamp;

    public ResignRequest() {}

    public ResignRequest(String id, String userId, String userName, int penaltyPercentage,
                         double depositRefund, double simpananWajibRefund, double totalRefund,
                         String status, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.penaltyPercentage = penaltyPercentage;
        this.depositRefund = depositRefund;
        this.simpananWajibRefund = simpananWajibRefund;
        this.totalRefund = totalRefund;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public int getPenaltyPercentage() { return penaltyPercentage; }
    public double getDepositRefund() { return depositRefund; }
    public double getSimpananWajibRefund() { return simpananWajibRefund; }
    public double getTotalRefund() { return totalRefund; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTimestamp() { return timestamp; }
}
