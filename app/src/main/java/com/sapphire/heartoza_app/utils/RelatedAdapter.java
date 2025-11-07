package com.sapphire.heartoza_app.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.products.ProductItemDto;

import java.util.ArrayList;
import java.util.List;

public class RelatedAdapter extends RecyclerView.Adapter<RelatedAdapter.VH> {

    public interface OnItemClick { void onClick(ProductItemDto item); }

    private final List<ProductItemDto> data;
    private final OnItemClick onItemClick;

    public RelatedAdapter(List<ProductItemDto> data, OnItemClick cb) {
        this.data = data != null ? data : new ArrayList<>();
        this.onItemClick = cb;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_related, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductItemDto p = data.get(pos);

        h.tvName.setText(p.name != null ? p.name : "");
        h.tvPrice.setText(String.format("%,.0f đ", p.price != null ? p.price : 0.0));

        String url = (p.thumbnailUrl != null && !p.thumbnailUrl.trim().isEmpty())
                ? p.thumbnailUrl
                : (p.imageUrl != null ? p.imageUrl : null);

        Glide.with(h.iv.getContext())
                .load(url != null ? url : R.drawable.no_image)
                .placeholder(R.drawable.placeholder)
                .into(h.iv);

        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) onItemClick.onClick(p);
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        TextView tvName, tvPrice;
        VH(@NonNull View v) {
            super(v);
            iv = v.findViewById(R.id.ivRelThumb);
            tvName = v.findViewById(R.id.tvRelName);
            tvPrice = v.findViewById(R.id.tvRelPrice);
        }
    }
}
