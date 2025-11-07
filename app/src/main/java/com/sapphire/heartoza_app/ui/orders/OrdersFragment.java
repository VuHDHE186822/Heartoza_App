package com.sapphire.heartoza_app.ui.orders;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.OrdersApi;
import com.sapphire.heartoza_app.data.api.ProfileApi;
import com.sapphire.heartoza_app.data.dto.orders.OrderListItemResponse;
import com.sapphire.heartoza_app.data.dto.paging.PagedResponse;
import com.sapphire.heartoza_app.data.dto.profile.UserProfileDto;

import java.text.NumberFormat;
import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment implements OrderListAdapter.Listener {

    private ProgressBar progress;
    private TextView tvError, tvEmpty, tvHeader;
    private RecyclerView rv;
    private OrderListAdapter adapter;

    private OrdersApi ordersApi;
    private ProfileApi profileApi;

    private Integer myUserId;

    @Nullable
    @Override public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inf.inflate(R.layout.fragment_orders, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        progress = v.findViewById(R.id.progress);
        tvError  = v.findViewById(R.id.tvError);
        tvEmpty  = v.findViewById(R.id.tvEmpty);
        tvHeader = v.findViewById(R.id.tvHeader);
        rv       = v.findViewById(R.id.rvOrders);

        ordersApi  = ApiClient.get(requireContext()).create(OrdersApi.class);
        profileApi = ApiClient.get(requireContext()).create(ProfileApi.class);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderListAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        loadUserThenOrders();
    }

    private void loadUserThenOrders() {
        showLoading(true);
        tvError.setVisibility(View.GONE);
        profileApi.me().enqueue(new Callback<UserProfileDto>() {
            @Override public void onResponse(Call<UserProfileDto> call, Response<UserProfileDto> res) {
                if (!res.isSuccessful() || res.body()==null) {
                    showError("Yêu cầu đăng nhập để xem đơn hàng.");
                    return;
                }
                myUserId = res.body().userId;
                loadOrders();
            }
            @Override public void onFailure(Call<UserProfileDto> call, Throwable t) {
                showError("Không tải được thông tin người dùng.");
            }
        });
    }

    private void loadOrders() {
        ordersApi.getList(myUserId, null, 1, 100, "-created")
                .enqueue(new Callback<PagedResponse<OrderListItemResponse>>() {
                    @Override
                    public void onResponse(Call<PagedResponse<OrderListItemResponse>> call, Response<PagedResponse<OrderListItemResponse>> res) {
                        showLoading(false);
                        if (!res.isSuccessful()) {
                            showError("Lỗi tải đơn hàng (" + res.code() + ")");
                            return;
                        }
                        PagedResponse<OrderListItemResponse> body = res.body();
                        List<OrderListItemResponse> items = (body != null && body.items != null) ? body.items : Collections.emptyList();
                        tvHeader.setText("📦 Đơn hàng của tôi");
                        if (items.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            adapter.setItems(new ArrayList<>());
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            adapter.setItems(items);
                        }
                    }

                    @Override public void onFailure(Call<PagedResponse<OrderListItemResponse>> call, Throwable t) {
                        showLoading(false);
                        showError("Lỗi kết nối khi tải đơn hàng.");
                    }
                });
    }

    private void showLoading(boolean b) {
        progress.setVisibility(b ? View.VISIBLE : View.GONE);
    }

    private void showError(String msg) {
        showLoading(false);
        tvError.setVisibility(View.VISIBLE);
        tvError.setText(msg);
        tvEmpty.setVisibility(View.GONE);
        adapter.setItems(new ArrayList<>());
    }

    @Override
    public void onClick(OrderListItemResponse item) {
        Bundle args = new Bundle();
        args.putInt("orderId", item.orderId);
        Navigation.findNavController(requireView()).navigate(R.id.orderDetailFragment, args);
    }
}
