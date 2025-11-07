// data/api/CartApi.java
package com.sapphire.heartoza_app.data.api;

import com.sapphire.heartoza_app.data.dto.cart.CartDto;
import com.sapphire.heartoza_app.data.dto.cart.UpdateQuantityRequest;
import retrofit2.Call;
import retrofit2.http.*;

public interface CartApi {

    @GET("api/Cart")
    Call<CartDto> getCart();

    @POST("api/Cart/AddItem")
    Call<Void> addItem(@Body AddCartItemRequest body);

    @POST("api/Cart/UpdateQuantity")
    Call<Void> updateQuantity(@Body UpdateQuantityRequest body);

    @DELETE("api/Cart/RemoveItem/{cartItemId}")
    Call<Void> removeItem(@Path("cartItemId") int cartItemId);

    // ---- Requests ----
    class AddCartItemRequest {
        public int productId;
        public int quantity;
        public AddCartItemRequest(int productId, int quantity) {
            this.productId = productId; this.quantity = quantity;
        }
    }
}
