package com.sapphire.heartoza_app.data.dto.orders;

import java.util.List;

public class OrderDto {
    public Integer orderId;
    public String orderCode;
    public String status;
    public Double grandTotal;
    public String comment;
    public String createdAt;
    public Integer shippingAddressId;
    public List<Item> items;
    public List<Payment> payments;

    public static class Item {
        public Integer orderItemId;
        public Integer productId;
        public String productName;
        public Integer quantity;
        public Double lineTotal;
    }

    public static class Payment {
        public Integer paymentId;
        public String method;
        public Double amount;
        public String status;
    }

    public static class ShippingAddressDto {
        public Integer addressId;
        public String fullName;
        public String line1;
        public String district;
        public String city;
        public String country;
        public String postalCode;
        public String phone;
        public Boolean isDefault;
    }

    public static class OrderListResponse {
        public List<OrderDto> items;
    }

    public static class GenericMessage {
        public String message;
    }

    public static class CancelRequest { public String reason; public CancelRequest(String r){ reason=r; } }
}
