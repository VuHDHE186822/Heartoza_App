package com.sapphire.heartoza_app.data.api;

import com.sapphire.heartoza_app.data.dto.orders.CancelOrderRequest;
import com.sapphire.heartoza_app.data.dto.orders.CreateOrderRequest;
import com.sapphire.heartoza_app.data.dto.orders.CreateOrderResponse;
import com.sapphire.heartoza_app.data.dto.orders.MessageResponse;
import com.sapphire.heartoza_app.data.dto.orders.OrderDto;
import com.sapphire.heartoza_app.data.dto.orders.OrderItem;
import com.sapphire.heartoza_app.data.dto.orders.OrderListItemResponse;
import com.sapphire.heartoza_app.data.dto.orders.OrderResponse;
import com.sapphire.heartoza_app.data.dto.orders.QuoteRequest;
import com.sapphire.heartoza_app.data.dto.orders.QuoteResponse;
import com.sapphire.heartoza_app.data.dto.paging.PagedResponse;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface OrdersApi {

    @POST("api/Orders")
    Call<OrderResponse> create(@Body CreateOrderRequest body);

    @GET("api/Orders") // (list theo FE: Orders?userId=...)
    Call<OrderDto.OrderListResponse> list(@Query("userId") Integer userId);

    // LIST: GET /api/Orders?userId=&status=&page=&pageSize=&sort=
    @GET("api/Orders")
    Call<PagedResponse<OrderListItemResponse>> getList(
            @Query("userId") Integer userId,
            @Query("status") String status,
            @Query("page") Integer page,
            @Query("pageSize") Integer pageSize,
            @Query("sort") String sort
    );

    // DETAIL: GET /api/Orders/{id}
    @GET("api/Orders/{id}")
    Call<OrderResponse> getById(@Path("id") int id);

    // CANCEL: PATCH /api/Orders/{id}/cancel
    @PATCH("api/Orders/{id}/cancel")
    Call<MessageResponse> cancel(@Path("id") int id, @Body CancelOrderRequest body);

    // ADDRESS BY SHIPPING ID: GET /api/Orders/address/{shippingId}
    @GET("api/Orders/address/{shippingId}")
    Call<AddressDto> getAddressByShippingId(@Path("shippingId") int shippingId);

    // QUOTE (nếu cần sau này)
    @POST("api/Orders/quote")
    Call<QuoteResponse> quote(@Body QuoteRequest body);
}
