package com.sapphire.heartoza_app.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.cart.CartItemDto;

import java.util.ArrayList;
import java.util.List;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.VH> {

    public interface Listener {
        void onIncrease(CartItemDto item);
        void onDecrease(CartItemDto item);
        void onRemove(CartItemDto item);
    }

    private final List<CartItemDto> items = new ArrayList<>();
    private final Listener listener;

    public CartItemAdapter(Listener listener) { this.listener = listener; }

    public void setItems(List<CartItemDto> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public List<CartItemDto> getItems() { return items; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        CartItemDto it = items.get(pos);

        h.tvName.setText(it.productName != null ? it.productName : "(Sản phẩm)");
        h.tvPrice.setText(String.format("%,.0f đ", it.unitPrice));
        h.tvQty.setText(String.valueOf(it.quantity));
        h.tvLineTotal.setText(String.format("%,.0f đ", it.calcLineTotal()));

        // 1) Nếu BE KHÔNG trả product/thumbnail → dùng cache + fallback gọi detail
        String thumb = null;

        // ưu tiên nếu trong item có product + thumbnail (phòng khi sau này BE có trả)
        if (it.product != null && it.product.thumbnailUrl != null && !it.product.thumbnailUrl.trim().isEmpty()) {
            thumb = it.product.thumbnailUrl;
        } else {
            // thử lấy từ cache theo productId
            thumb = CartThumbCache.get(it.productId);
            if (thumb == null) {
                // gọi nhẹ detail để lấy ảnh, rồi cache + refresh đúng item
                com.sapphire.heartoza_app.core.ApiClient.get(h.ivThumb.getContext())
                        .create(com.sapphire.heartoza_app.data.api.ProductApi.class)
                        .getProductDetail(it.productId, false)
                        .enqueue(new retrofit2.Callback<com.sapphire.heartoza_app.data.dto.products.ProductDetailDto>() {
                            @Override
                            public void onResponse(retrofit2.Call<com.sapphire.heartoza_app.data.dto.products.ProductDetailDto> call,
                                                   retrofit2.Response<com.sapphire.heartoza_app.data.dto.products.ProductDetailDto> res) {
                                if (!res.isSuccessful() || res.body() == null) return;
                                var d = res.body();
                                String resolved =
                                        (d.primaryImageUrl != null && !d.primaryImageUrl.trim().isEmpty()) ? d.primaryImageUrl :
                                                (d.images != null && !d.images.isEmpty() && d.images.get(0).url != null) ? d.images.get(0).url :
                                                        null;
                                if (resolved != null) {
                                    CartThumbCache.put(it.productId, resolved);
                                    int adapterPos = h.getBindingAdapterPosition();
                                    if (adapterPos != RecyclerView.NO_POSITION) {
                                        notifyItemChanged(adapterPos);
                                    }
                                }
                            }
                            @Override public void onFailure(retrofit2.Call<com.sapphire.heartoza_app.data.dto.products.ProductDetailDto> call, Throwable t) { }
                        });
            }
        }

        com.bumptech.glide.Glide.with(h.ivThumb.getContext())
                .load(thumb != null ? thumb : R.drawable.no_image)  // anh đã có placeholder/no_image
                .placeholder(R.drawable.placeholder)
                .centerCrop()
                .into(h.ivThumb);

        h.btnMinus.setEnabled(it.quantity > 1);
        h.btnMinus.setOnClickListener(v -> { if (listener != null) listener.onDecrease(it); });
        h.btnPlus.setOnClickListener(v -> { if (listener != null) listener.onIncrease(it); });
        h.btnRemove.setOnClickListener(v -> { if (listener != null) listener.onRemove(it); });
    }


    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvName, tvPrice, tvQty, tvLineTotal;
        ImageButton btnMinus, btnPlus, btnRemove;
        VH(@NonNull View v) {
            super(v);
            ivThumb = v.findViewById(R.id.ivThumb);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvQty = v.findViewById(R.id.tvQty);
            tvLineTotal = v.findViewById(R.id.tvLineTotal);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
