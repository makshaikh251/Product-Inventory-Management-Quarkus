package org.example.dto;

public class StockNotificationRequest {
    private String productId;
    private String productName;
    private int currentStock;
    private String reason;

    public StockNotificationRequest() {
    }

    public StockNotificationRequest(String productId, String productName, int currentStock, String reason) {
        this.productId = productId;
        this.productName = productName;
        this.currentStock = currentStock;
        this.reason = reason;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
