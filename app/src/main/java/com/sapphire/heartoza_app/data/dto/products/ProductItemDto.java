package com.sapphire.heartoza_app.data.dto.products;

public class ProductItemDto {
    public Integer productId;
    public String name;
    public Double price;
    public String thumbnailUrl;  // nếu BE có
    public String imageUrl;      // fallback
}