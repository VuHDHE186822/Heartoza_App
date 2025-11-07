package com.sapphire.heartoza_app.ui.orders;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.orders.OrderListItemResponse;

import java.text.NumberFormat;
import java.util.*;

public class OrderListAdapter extends RecyclerView.Adapter<OrderListAdapter.VH> {

    public interface Listener { void onClick(OrderListItemResponse item); }

    private List<OrderListItemResponse> data;
    private final Listener listener;
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));

    public OrderListAdapter(List<OrderListItemResponse> data, Listener l) {
        this.data = data;
        this.listener = l;
    }

    public void setItems(List<OrderListItemResponse> items){
        this.data = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvCode, tvDate, tvTotal, tvStatus;
        public VH(@NonNull View v) {
            super(v);
            tvCode = v.findViewById(R.id.tvCode);
            tvDate = v.findViewById(R.id.tvDate);
            tvTotal= v.findViewById(R.id.tvTotal);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_order, p, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        OrderListItemResponse o = data.get(i);
        h.tvCode.setText(o.orderCode != null ? o.orderCode : ("#" + o.orderId));
        h.tvTotal.setText(nf.format(o.grandTotal != null ? o.grandTotal : 0) + " ₫");
        h.tvDate.setText(o.createdAt != null ? o.createdAt.replace('T',' ').replace('Z',' ') : "--");
        h.tvStatus.setText(statusLabel(o.status));

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(o);
        });
    }

    @Override public int getItemCount() { return data != null ? data.size() : 0; }

    private String statusLabel(String s){
        if (s == null) return "⏳ Chờ xử lý";
        switch (s){
            case "Pending": return "⏳ Chờ xử lý";
            case "Packing": return "📦 Đang đóng gói";
            case "Shipped": return "🚚 Đã vận chuyển";
            case "Delivering": return "🚛 Đang giao hàng";
            case "Paid": return "✅ Đã thanh toán";
            case "Delivered": return "✅ Đã giao";
            case "Cancelled": return "❌ Đã hủy";
            default: return s;
        }
    }
}
