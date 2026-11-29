package com.example.demokoperasikita.model;

public class Order {
    private String id;
    private String buyerId;
    private String buyerName;
    private String sellerId;
    private String sellerName;
    private String itemId;
    private String itemTitle;
    private double totalPrice;
    private int rentalDuration; // 0 if regular item
    private String rentalUnit; // "HARI", "JAM", or ""
    private String status; // "DIBAYAR_TERTAHAN", "SELESAI", "DIBATALKAN"
    private long timestamp;

    public Order() {}

    public Order(String id, String buyerId, String buyerName, String sellerId, String sellerName,
                 String itemId, String itemTitle, double totalPrice, int rentalDuration,
                 String rentalUnit, String status, long timestamp) {
        this.id = id;
        this.buyerId = buyerId;
        this.buyerName = buyerName;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.totalPrice = totalPrice;
        this.rentalDuration = rentalDuration;
        this.rentalUnit = rentalUnit;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getBuyerId() { return buyerId; }
    public String getBuyerName() { return buyerName; }
    public String getSellerId() { return sellerId; }
    public String getSellerName() { return sellerName; }
    public String getItemId() { return itemId; }
    public String getItemTitle() { return itemTitle; }
    public double getTotalPrice() { return totalPrice; }
    public int getRentalDuration() { return rentalDuration; }
    public String getRentalUnit() { return rentalUnit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getTimestamp() { return timestamp; }
}
