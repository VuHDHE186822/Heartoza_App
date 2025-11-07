// data/dto/cart/CartDto.java
package com.sapphire.heartoza_app.data.dto.cart;

import java.util.List;

public class CartDto {
    public int cartId;
    public int userId;
    public List<CartItemDto> cartItems;

    public int totalQuantity() {
        int s = 0; if (cartItems != null) for (CartItemDto i : cartItems) s += i.quantity; return s;
    }
    public long subtotal() {
        long s = 0; if (cartItems != null) for (CartItemDto i : cartItems) s += i.lineTotal; return s;
    }
}
