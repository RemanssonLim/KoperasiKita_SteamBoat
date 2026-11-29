package com.example.demokoperasikita.model;

public class TopUpRequest {
    private String id;
    private String userId;
    private String userName;
    private double amount;
    private String proofUri;
    private String status; // "MENUNGGU", "DISETUJUI", "DITOLAK"
    private long timestamp;

    public TopUpRequest() {}

    public TopUpRequest(String id, String userId, String userName, double amount, String proofUri, String status, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.amount = amount;
        this.proofUri = proofUri;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public double getAmount() { return amount; }
    public String getProofUri() { return proofUri; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTimestamp() { return timestamp; }
}
