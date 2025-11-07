package com.sapphire.heartoza_app.utils;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.products.ProductMediaDto;

public class ThumbsAdapter extends RecyclerView.Adapter<ThumbsAdapter.VH> {
    public interface OnThumbClick { void onClick(String url); }
    private final java.util.List<ProductMediaDto> data; private final OnThumbClick cb;
    public ThumbsAdapter(java.util.List<ProductMediaDto> d, OnThumbClick cb){ this.data=d; this.cb=cb; }
    static class VH extends RecyclerView.ViewHolder { ImageView iv; VH(View v){ super(v); iv = v.findViewById(R.id.ivThumb);} }
    @Override public VH onCreateViewHolder(ViewGroup p, int v){ return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_thumb, p, false)); }
    @Override public void onBindViewHolder(VH h, int i){
        String url = data.get(i).url;
        Glide.with(h.iv.getContext()).load(url).into(h.iv);
        h.itemView.setOnClickListener(v -> cb.onClick(url));
    }
    @Override public int getItemCount(){ return data==null?0:data.size(); }
}