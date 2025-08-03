package com.canteen.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private int userId;
    private LocalDateTime orderTimestamp;
    private String status;
    private LocalDate fulfillmentDate;

    // --- Getters ---
    public int getOrderId() {
        return orderId;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDateTime getOrderTimestamp() {
        return orderTimestamp;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getFulfillmentDate() {
        return fulfillmentDate;
    }

    // --- Setters ---
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setOrderTimestamp(LocalDateTime orderTimestamp) {
        this.orderTimestamp = orderTimestamp;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFulfillmentDate(LocalDate fulfillmentDate) {
        this.fulfillmentDate = fulfillmentDate;
    }
}