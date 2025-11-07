package com.sapphire.heartoza_app.data.dto.orders;

import com.google.gson.annotations.SerializedName;

public class OrderItemResponse {

    @SerializedName(value = "orderItemId", alternate = {"OrderItemId"})
    public Integer orderItemId;

    @SerializedName(value = "orderId", alternate = {"OrderId"})
    public Integer orderId;

    @SerializedName(value = "productId", alternate = {"ProductId"})
    public Integer productId;

    @SerializedName(value = "productName", alternate = {"ProductName"})
    public String productName;

    @SerializedName(value = "productImage", alternate = {"ProductImage"})
    public String productImage;

    @SerializedName(value = "quantity", alternate = {"Quantity"})
    public Integer quantity;

    @SerializedName(value = "unitPrice", alternate = {"UnitPrice"})
    public Double unitPrice;

    @SerializedName(value = "lineTotal", alternate = {"LineTotal"})
    public Double lineTotal;

    @SerializedName(value = "note", alternate = {"Note"})
    public String note;
}
