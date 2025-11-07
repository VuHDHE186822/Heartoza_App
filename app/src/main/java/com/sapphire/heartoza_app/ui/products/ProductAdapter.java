package com.sapphire.heartoza_app.ui.products;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.products.ProductDto;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    // === Interface click item ===
    public interface OnItemClickListener {
        void onItemClick(ProductDto product);
    }

    private List<ProductDto> items;
    private final OnItemClickListener listener;

    // === Constructor ===
    public ProductAdapter(List<ProductDto> items, OnItemClickListener listener) {
        this.items = (items != null) ? items : new ArrayList<>();
        this.listener = listener;
    }

    // === Set / update list ===
    public void setItems(List<ProductDto> list) {
        this.items = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ProductDto pr = items.get(position);

        // Tên & giá
        h.name.setText(pr.name != null ? pr.name : "(Không tên)");
        h.price.setText(String.format("%,.0f₫", pr.price));

        // Ảnh
        Glide.with(h.img.getContext())
                .load(pr.thumbnailUrl != null && !pr.thumbnailUrl.trim().isEmpty()
                        ? pr.thumbnailUrl
                        : R.drawable.placeholder)
                .placeholder(R.drawable.placeholder)
                .into(h.img);

        // Click item
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(pr);
        });
    }

    @Override
    public int getItemCount() {
        return (items != null) ? items.size() : 0;
    }

    // === ViewHolder ===
    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, price;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.productImage);
            name = v.findViewById(R.id.productName);
            price = v.findViewById(R.id.productPrice);
        }
    }
}
