package com.sapphire.heartoza_app.data.dto.cart;

import com.sapphire.heartoza_app.data.dto.products.ProductDto;

public class CartItemDto {
    public int cartItemId;
    public int productId;
    public String productName;
    public double unitPrice;
    public int quantity;
    public String thumbnailUrl; // ✅ thêm

    public Integer availableStock; // có thể null → coi như 9999
    public double lineTotal;       // server có thể không trả → tự tính
    public ProductDto product;     // optional (nếu BE trả)

    public double calcLineTotal() {
        return (unitPrice) * (quantity);
    }
}
