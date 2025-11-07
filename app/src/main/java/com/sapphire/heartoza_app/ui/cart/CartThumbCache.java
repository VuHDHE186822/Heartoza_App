package com.sapphire.heartoza_app.ui.cart;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/** Cache rất nhẹ cho thumbnail theo productId (sống theo process). */
public class CartThumbCache {
    private static final Map<Integer, String> MAP = new ConcurrentHashMap<>();

    public static String get(int productId) {
        return MAP.get(productId);
    }

    public static void put(int productId, String url) {
        if (url == null || url.trim().isEmpty()) return;
        MAP.put(productId, url);
    }
}
