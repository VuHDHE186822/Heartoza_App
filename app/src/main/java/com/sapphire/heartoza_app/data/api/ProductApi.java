package com.sapphire.heartoza_app.data.api;

import com.sapphire.heartoza_app.data.dto.paging.PagedResult;
import com.sapphire.heartoza_app.data.dto.products.ProductDto;
import com.sapphire.heartoza_app.data.dto.products.ProductItemDto;
import com.sapphire.heartoza_app.data.dto.products.ProductDetailDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ProductApi {

    @GET("api/Products/top-selling")
    Call<List<ProductDto>> getTopSelling(@Query("top") int top);

    // ✅ Đổi generic từ ProductDto -> ProductItemDto
    @GET("api/Products")
    Call<PagedResult<ProductItemDto>> getProducts(
            @Query("isActive") boolean isActive,
            @Query("categoryId") Integer categoryId,
            @Query("q") String search
    );

    @GET("api/Products/{id}")
    Call<ProductDetailDto> getProductDetail(@Path("id") int id, @Query("includeInactive") boolean includeInactive);
}
