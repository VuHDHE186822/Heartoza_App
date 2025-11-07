package com.sapphire.heartoza_app.data.dto.orders;

import com.sapphire.heartoza_app.data.api.OrdersApi;

import java.util.List;

public class CreateOrderRequest {
    public Integer shippingAddressId; // bắt buộc có SĐT hợp lệ (FE filter)
    public Integer shippingFee;       // 0 cho COD
    public String method;             // "COD"
    public String comment;            // ghi chú
    public List<OrderItem> items;     // productId + quantity

    public static class Item {
        public int productId;
        public int quantity;
        public Item(int pid, int qty){ this.productId = pid; this.quantity = qty; }
    }
}
