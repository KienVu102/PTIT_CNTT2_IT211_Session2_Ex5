package com.example.session2_ex5.model;

import java.time.LocalDateTime;

public class WishLog {
    private String wishType;
    private String detail;
    private String status;
    private String responseMessage;
    private String timestamp;

    public WishLog(String wishType, String detail, String status, String responseMessage) {
        this.wishType = wishType;
        this.detail = detail;
        this.status = status;
        this.responseMessage = responseMessage;
        this.timestamp = LocalDateTime.now().toString();
    }

    public String getWishType() { return wishType; }
    public String getDetail() { return detail; }
    public String getStatus() { return status; }
    public String getResponseMessage() { return responseMessage; }
    public String getTimestamp() { return timestamp; }
}