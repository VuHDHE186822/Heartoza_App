package com.sapphire.heartoza_app.data.dto.orders;

import java.util.List;

public class QuoteResponse {
    public double subtotal;
    public double shippingFee;
    public double grandTotal;
    public boolean hasGiftBox;
    public List<Integer> missingProductIds;
}
