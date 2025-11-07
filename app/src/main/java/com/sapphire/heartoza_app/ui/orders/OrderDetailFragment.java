package com.sapphire.heartoza_app.ui.orders;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.OrdersApi;
import com.sapphire.heartoza_app.data.dto.orders.*;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;

import java.text.NumberFormat;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailFragment extends Fragment {

    private TextView tvCode, tvStatus, tvDate, tvGrand;
    private TextView tvAddress, tvPhone, tvAddrLines, tvComment;
    private Button btnCancel;
    private RecyclerView rvItems;
    private ProgressBar progress;
    private TextView tvError;

    private OrdersApi ordersApi;
    private int orderId;
    private OrderResponse order;
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inf.inflate(R.layout.fragment_order_detail, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        Bundle args = getArguments();
        orderId = (args != null) ? args.getInt("orderId", 0) : 0;

        tvCode = v.findViewById(R.id.tvCode);
        tvStatus = v.findViewById(R.id.tvStatus);
        tvDate = v.findViewById(R.id.tvDate);
        tvGrand = v.findViewById(R.id.tvGrand);
        tvAddress = v.findViewById(R.id.tvAddressName);
        tvPhone = v.findViewById(R.id.tvAddressPhone);
        tvAddrLines = v.findViewById(R.id.tvAddressLines);
        tvComment = v.findViewById(R.id.tvComment);
        btnCancel = v.findViewById(R.id.btnCancel);
        rvItems = v.findViewById(R.id.rvItems);
        progress = v.findViewById(R.id.progress);
        tvError = v.findViewById(R.id.tvError);

        ordersApi = ApiClient.get(requireContext()).create(OrdersApi.class);

        rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvItems.setAdapter(new OrderItemAdapter(new ArrayList<>()));

        loadOrder();
    }

    private void loadOrder() {
        showLoading(true);
        tvError.setVisibility(View.GONE);

        ordersApi.getById(orderId).enqueue(new Callback<OrderResponse>() {
            @Override public void onResponse(Call<OrderResponse> call, Response<OrderResponse> res) {
                if (!res.isSuccessful() || res.body()==null) {
                    showError("Không tải được chi tiết đơn hàng ("+res.code()+")");
                    return;
                }
                order = res.body();
                bindOrder(order);

                if (order.shippingAddressId != null && order.shippingAddressId > 0) {
                    ordersApi.getAddressByShippingId(order.shippingAddressId)
                            .enqueue(new Callback<AddressDto>() {
                                @Override public void onResponse(Call<AddressDto> call, Response<AddressDto> res2) {
                                    showLoading(false);
                                    if (res2.isSuccessful() && res2.body()!=null) bindAddress(res2.body());
                                }
                                @Override public void onFailure(Call<AddressDto> call, Throwable t) {
                                    showLoading(false);
                                }
                            });
                } else {
                    showLoading(false);
                }
            }
            @Override public void onFailure(Call<OrderResponse> call, Throwable t) {
                showError("Lỗi kết nối khi tải đơn hàng.");
            }
        });
    }

    private void bindOrder(OrderResponse o) {
        tvCode.setText(o.orderCode != null ? o.orderCode : "#"+o.orderId);
        tvStatus.setText(statusLabel(o.status));
        tvDate.setText(o.createdAt != null ? o.createdAt.replace('T',' ').replace('Z',' ') : "--");
        tvGrand.setText(nf.format(o.grandTotal != null ? o.grandTotal : 0) + " ₫");
        tvComment.setText(o.comment != null && !o.comment.trim().isEmpty() ? o.comment : "—");

        // items
        List<OrderItemResponse> items = (o.items != null) ? o.items : Collections.emptyList();
        ((OrderItemAdapter)rvItems.getAdapter()).setItems(items);

        // cancel button
        btnCancel.setVisibility("Pending".equalsIgnoreCase(o.status) ? View.VISIBLE : View.GONE);
        btnCancel.setOnClickListener(v -> confirmCancel());
    }

    private void bindAddress(AddressDto a) {
        tvAddress.setText(a.fullName != null ? a.fullName : "");
        tvPhone.setText(a.phone != null ? a.phone : "");
        String line = (a.line1 != null ? a.line1 : "") +
                (a.district != null ? (", " + a.district) : "") +
                (a.city != null ? (", " + a.city) : "");
        String tail = (a.country != null ? a.country : "") +
                (a.postalCode != null && !a.postalCode.isEmpty() ? (" • " + a.postalCode) : "");
        tvAddrLines.setText(line + (tail.isEmpty() ? "" : ("\n" + tail)));
    }

    private void confirmCancel() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hủy đơn hàng")
                .setMessage("Bạn có chắc chắn muốn hủy đơn này không?")
                .setNegativeButton("Không", null)
                .setPositiveButton("Hủy đơn", (d,w)-> {
                    String reason = ""; // có thể show EditText nếu cần
                    ordersApi.cancel(orderId, new CancelOrderRequest(reason))
                            .enqueue(new Callback<MessageResponse>() {
                                @Override public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                                    if (res.isSuccessful()) {
                                        Toast.makeText(requireContext(), "Đã hủy đơn.", Toast.LENGTH_SHORT).show();
                                        // reload
                                        loadOrder();
                                    } else {
                                        Toast.makeText(requireContext(), "Không thể hủy ("+res.code()+")", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override public void onFailure(Call<MessageResponse> call, Throwable t) {
                                    Toast.makeText(requireContext(), "Lỗi mạng khi hủy", Toast.LENGTH_SHORT).show();
                                }
                            });
                }).show();
    }

    private void showLoading(boolean b){
        progress.setVisibility(b ? View.VISIBLE : View.GONE);
    }
    private void showError(String msg){
        showLoading(false);
        tvError.setVisibility(View.VISIBLE);
        tvError.setText(msg);
    }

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

    /* ---------- Items adapter (nội bộ) ---------- */
    static class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.VH> {
        private List<OrderItemResponse> data = new ArrayList<>();
        private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi","VN"));

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvQty, tvLine;
            VH(@NonNull View v){
                super(v);
                tvName = v.findViewById(R.id.tvItemName);
                tvQty  = v.findViewById(R.id.tvItemQty);
                tvLine = v.findViewById(R.id.tvItemLineTotal);
            }
        }

        OrderItemAdapter(List<OrderItemResponse> init){ if (init!=null) data = init; }

        void setItems(List<OrderItemResponse> items){
            data = (items!=null) ? items : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_order_product, p, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int i) {
            OrderItemResponse it = data.get(i);
            h.tvName.setText(it.productName != null ? it.productName : ("#" + it.productId));
            h.tvQty.setText("SL: " + it.quantity);
            double line = (it.lineTotal != null) ? it.lineTotal : ((it.unitPrice != null ? it.unitPrice : 0) * it.quantity);
            h.tvLine.setText(nf.format(line) + " ₫");
        }

        @Override public int getItemCount() { return data!=null ? data.size() : 0; }
    }
}
