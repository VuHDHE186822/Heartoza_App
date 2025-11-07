package com.sapphire.heartoza_app.data.dto.orders;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderResponse {

    @SerializedName(value = "orderId", alternate = {"OrderId"})
    public Integer orderId;

    @SerializedName(value = "orderCode", alternate = {"OrderCode"})
    public String orderCode;

    @SerializedName(value = "userId", alternate = {"UserId"})
    public Integer userId;

    @SerializedName(value = "shippingAddressId", alternate = {"ShippingAddressId"})
    public Integer shippingAddressId;

    @SerializedName(value = "subtotal", alternate = {"Subtotal"})
    public Double subtotal;

    @SerializedName(value = "shippingFee", alternate = {"ShippingFee"})
    public Double shippingFee;

    @SerializedName(value = "grandTotal", alternate = {"GrandTotal"})
    public Double grandTotal;

    @SerializedName(value = "status", alternate = {"Status"})
    public String status;

    @SerializedName(value = "createdAt", alternate = {"CreatedAt"})
    public String createdAt;

    @SerializedName(value = "comment", alternate = {"Comment"})
    public String comment;

    @SerializedName(value = "items", alternate = {"Items"})
    public List<OrderItemResponse> items;

    @SerializedName(value = "payments", alternate = {"Payments"})
    public List<PaymentResponse> payments;

    @SerializedName(value = "shipments", alternate = {"Shipments"})
    public List<ShipmentResponse> shipments;

    // --- Nested DTOs to match BE projections ---

    public static class PaymentResponse {
        @SerializedName(value = "paymentId", alternate = {"PaymentId"})
        public Integer paymentId;

        @SerializedName(value = "amount", alternate = {"Amount"})
        public Double amount;

        @SerializedName(value = "method", alternate = {"Method"})
        public String method;

        @SerializedName(value = "status", alternate = {"Status"})
        public String status;

        @SerializedName(value = "createdAt", alternate = {"CreatedAt"})
        public String createdAt;
    }

    public static class ShipmentResponse {
        @SerializedName(value = "shipmentId", alternate = {"ShipmentId"})
        public Integer shipmentId;

        @SerializedName(value = "carrier", alternate = {"Carrier"})
        public String carrier;

        @SerializedName(value = "trackingCode", alternate = {"TrackingCode"})
        public String trackingCode;

        @SerializedName(value = "status", alternate = {"Status"})
        public String status;

        @SerializedName(value = "createdAt", alternate = {"CreatedAt"})
        public String createdAt;
    }
}
