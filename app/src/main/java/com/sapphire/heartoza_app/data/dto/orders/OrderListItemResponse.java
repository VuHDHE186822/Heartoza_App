package com.sapphire.heartoza_app.data.dto.orders;

import com.google.gson.annotations.SerializedName;

public class OrderListItemResponse {
    @SerializedName(value = "orderId", alternate = {"OrderId"})
    public Integer orderId;

    @SerializedName(value = "orderCode", alternate = {"OrderCode"})
    public String orderCode;

    @SerializedName(value = "userId", alternate = {"UserId"})
    public Integer userId;

    @SerializedName(value = "status", alternate = {"Status"})
    public String status;

    @SerializedName(value = "grandTotal", alternate = {"GrandTotal"})
    public Double grandTotal;

    @SerializedName(value = "createdAt", alternate = {"CreatedAt"})
    public String createdAt;
}
