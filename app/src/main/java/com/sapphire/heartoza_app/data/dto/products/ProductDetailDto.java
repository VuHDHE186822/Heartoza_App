package com.sapphire.heartoza_app.data.dto.products;

public class ProductDetailDto {
    public Integer productId;
    public String name;
    public String sku;
    public Double price;
    public Integer categoryId;
    public String categoryName;
    public Boolean isActive;
    public String createdAt;       // ISO string
    public Integer onHand;
    public String primaryImageUrl;
    public java.util.List<ProductMediaDto> images;
}