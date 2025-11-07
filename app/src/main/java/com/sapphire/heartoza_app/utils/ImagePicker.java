package com.sapphire.heartoza_app.utils;

import com.sapphire.heartoza_app.data.dto.products.ProductDetailDto;
import com.sapphire.heartoza_app.data.dto.products.ProductItemDto;

public final class ImagePicker {
    private ImagePicker() {}
    public static String pickMain(ProductDetailDto p) {
        if (p == null) return null;
        if (p.primaryImageUrl != null && !p.primaryImageUrl.trim().isEmpty()) return p.primaryImageUrl;
        if (p.images != null && !p.images.isEmpty() && p.images.get(0).url != null) return p.images.get(0).url;
        return null;
    }
    public static String pickThumb(ProductItemDto i){
        if (i == null) return null;
        if (i.thumbnailUrl != null && !i.thumbnailUrl.trim().isEmpty()) return i.thumbnailUrl;
        if (i.imageUrl != null && !i.imageUrl.trim().isEmpty()) return i.imageUrl;
        return null;
    }
}
