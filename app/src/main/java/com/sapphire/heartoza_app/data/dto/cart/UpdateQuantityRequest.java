// data/dto/cart/UpdateQuantityRequest.java
package com.sapphire.heartoza_app.data.dto.cart;

public class UpdateQuantityRequest {
    public int cartItemId;
    public int quantity;

    public UpdateQuantityRequest(int id, int q){ this.cartItemId = id; this.quantity = q; }

}
