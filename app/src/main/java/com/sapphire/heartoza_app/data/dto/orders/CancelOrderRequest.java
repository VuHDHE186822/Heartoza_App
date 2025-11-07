package com.sapphire.heartoza_app.data.dto.orders;

public class CancelOrderRequest {
    public String reason;
    public CancelOrderRequest() {}
    public CancelOrderRequest(String r){ this.reason = r; }
}
