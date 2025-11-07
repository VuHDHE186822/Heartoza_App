package com.sapphire.heartoza_app.data.dto.orders;

public class OrderItem {
    public int productId;
    public int quantity;

    public OrderItem(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}
