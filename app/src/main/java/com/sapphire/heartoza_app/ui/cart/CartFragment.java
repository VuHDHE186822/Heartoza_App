package com.sapphire.heartoza_app.ui.cart;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.CartApi;
import com.sapphire.heartoza_app.data.api.OrdersApi;
import com.sapphire.heartoza_app.data.api.ProfileApi;
import com.sapphire.heartoza_app.data.dto.cart.CartDto;
import com.sapphire.heartoza_app.data.dto.cart.CartItemDto;
import com.sapphire.heartoza_app.data.dto.cart.UpdateQuantityRequest;
import com.sapphire.heartoza_app.data.dto.orders.CreateOrderRequest;
import com.sapphire.heartoza_app.data.dto.orders.OrderItem;
import com.sapphire.heartoza_app.data.dto.orders.OrderResponse;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;
import com.sapphire.heartoza_app.data.dto.profile.UserProfileDto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private TextView tvSubtotal, tvEmpty;
    private Button btnCheckout;
    private CartItemAdapter adapter;

    // Notes UI
    private EditText edtAccessory, edtCardMessage, edtWish;
    private Spinner spLed;

    // Profile/Address
    private final Pattern PHONE_RE = Pattern.compile("^[0-9+()\\s-]{8,}$");
    private Integer selectedAddressId = null;
    private boolean hasUsableAddress = false;

    // APIs
    private CartApi cartApi;
    private OrdersApi ordersApi;
    private ProfileApi profileApi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inf.inflate(R.layout.fragment_cart, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        rvCart      = v.findViewById(R.id.rvCart);
        tvSubtotal  = v.findViewById(R.id.tvSubtotal);
        tvEmpty     = v.findViewById(R.id.tvEmpty);
        btnCheckout = v.findViewById(R.id.btnCheckout);

        // Notes controls
        edtAccessory   = v.findViewById(R.id.edtAccessory);
        edtCardMessage = v.findViewById(R.id.edtCardMessage);
        edtWish        = v.findViewById(R.id.edtWish);
        spLed          = v.findViewById(R.id.spLed);

        cartApi    = ApiClient.get(requireContext()).create(CartApi.class);
        ordersApi  = ApiClient.get(requireContext()).create(OrdersApi.class);
        profileApi = ApiClient.get(requireContext()).create(ProfileApi.class);

        // Spinner LED
        ArrayAdapter<String> ledAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Không", "Có"}
        );
        spLed.setAdapter(ledAdapter);
        spLed.setSelection(0);

        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartItemAdapter(new CartItemAdapter.Listener() {
            @Override public void onIncrease(CartItemDto item) {
                updateQuantity(item, item.quantity + 1);
            }
            @Override public void onDecrease(CartItemDto item) {
                if (item.quantity > 1) updateQuantity(item, item.quantity - 1);
            }
            @Override public void onRemove(CartItemDto item) {
                removeItem(item.cartItemId);
            }
        });
        rvCart.setAdapter(adapter);

        btnCheckout.setOnClickListener(v1 -> checkout());

        // load data
        loadCart();
        loadAddresses();
    }

    /* ===================== LOAD DATA ===================== */

    private void loadCart() {
        cartApi.getCart().enqueue(new Callback<CartDto>() {
            @Override public void onResponse(Call<CartDto> call, Response<CartDto> res) {
                if (!res.isSuccessful() || res.body() == null) {
                    Toast.makeText(requireContext(), "Không tải được giỏ hàng", Toast.LENGTH_SHORT).show();
                    toggleEmpty(true);
                    return;
                }
                List<CartItemDto> list = res.body().cartItems != null ? res.body().cartItems : new ArrayList<>();
                for (CartItemDto it : list) {
                    if (it.availableStock == null) it.availableStock = 9999;
                }
                adapter.setItems(list);
                refreshSubtotal();
                toggleEmpty(list.isEmpty());
            }
            @Override public void onFailure(Call<CartDto> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                toggleEmpty(true);
            }
        });
    }

    private void loadAddresses() {
        profileApi.me().enqueue(new Callback<UserProfileDto>() {
            @Override public void onResponse(Call<UserProfileDto> call, Response<UserProfileDto> res) {
                if (!res.isSuccessful() || res.body() == null) {
                    hasUsableAddress = false;
                    selectedAddressId = null;
                    refreshSubtotal();
                    return;
                }
                UserProfileDto me = res.body();
                List<AddressDto> raw = me.addresses != null ? me.addresses : new ArrayList<>();

                // lọc địa chỉ có SĐT hợp lệ
                List<AddressDto> usable = new ArrayList<>();
                for (AddressDto a : raw) {
                    String p = a.phone == null ? "" : a.phone.trim();
                    if (PHONE_RE.matcher(p).matches()) usable.add(a);
                }

                if (usable.isEmpty()) {
                    hasUsableAddress = false;
                    selectedAddressId = null;
                    Toast.makeText(requireContext(), "Chưa có địa chỉ giao hàng hợp lệ (thiếu SĐT).", Toast.LENGTH_SHORT).show();
                } else {
                    hasUsableAddress = true;
                    AddressDto def = null;
                    for (AddressDto a : usable) {
                        if (Boolean.TRUE.equals(a.isDefault)) { def = a; break; }
                    }
                    selectedAddressId = def != null ? def.addressId : usable.get(0).addressId;
                }
                refreshSubtotal(); // cập nhật enable nút
            }
            @Override public void onFailure(Call<UserProfileDto> call, Throwable t) {
                hasUsableAddress = false;
                selectedAddressId = null;
                refreshSubtotal();
            }
        });
    }

    /* ===================== CART OPS ===================== */

    private void updateQuantity(CartItemDto item, int newQty) {
        if (item.availableStock != null && newQty > item.availableStock) {
            Toast.makeText(requireContext(), "Chỉ còn " + item.availableStock + " sản phẩm trong kho.", Toast.LENGTH_SHORT).show();
            return;
        }
        cartApi.updateQuantity(new UpdateQuantityRequest(item.cartItemId, newQty))
                .enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> call, Response<Void> res) {
                        if (!res.isSuccessful()) {
                            Toast.makeText(requireContext(), "Cập nhật số lượng thất bại", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        item.quantity = newQty;
                        adapter.notifyDataSetChanged();
                        refreshSubtotal();
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(requireContext(), "Lỗi mạng", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void removeItem(int cartItemId) {
        cartApi.removeItem(cartItemId).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> res) {
                if (!res.isSuccessful()) {
                    Toast.makeText(requireContext(), "Xóa sản phẩm thất bại", Toast.LENGTH_SHORT).show();
                    return;
                }
                List<CartItemDto> cur = new ArrayList<>(adapter.getItems());
                for (int i = 0; i < cur.size(); i++) {
                    if (cur.get(i).cartItemId == cartItemId) { cur.remove(i); break; }
                }
                adapter.setItems(cur);
                refreshSubtotal();
                toggleEmpty(cur.isEmpty());
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /* ===================== UI HELPERS ===================== */

    private void refreshSubtotal() {
        double subtotal = 0;
        for (CartItemDto it : adapter.getItems()) subtotal += it.calcLineTotal();
        tvSubtotal.setText(String.format("%,.0f đ", subtotal));
        // nút chỉ bật khi có item + có địa chỉ hợp lệ
        btnCheckout.setEnabled(!adapter.getItems().isEmpty() && hasUsableAddress && selectedAddressId != null);
    }

    private void toggleEmpty(boolean isEmpty) {
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvCart.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    /* ===================== CHECKOUT (COD) ===================== */

    private void checkout() {
        List<CartItemDto> items = adapter.getItems();
        if (items.isEmpty()) return;

        if (selectedAddressId == null || !hasUsableAddress) {
            Toast.makeText(requireContext(), "Vui lòng thêm/chọn địa chỉ giao hàng hợp lệ (có SĐT).", Toast.LENGTH_SHORT).show();
            return;
        }

        // Ghi chú giống FE: accessory / led / cardMessage / wish
        String accessory   = safeText(edtAccessory);
        String led         = (spLed.getSelectedItem() != null ? spLed.getSelectedItem().toString() : "Không");
        String cardMessage = safeText(edtCardMessage);
        String wish        = safeText(edtWish);

        if (TextUtils.isEmpty(accessory) || TextUtils.isEmpty(cardMessage) || TextUtils.isEmpty(wish)) {
            Toast.makeText(requireContext(), "Vui lòng điền đủ ghi chú: Phụ kiện, Lời nhắn, Mong muốn.", Toast.LENGTH_SHORT).show();
            return;
        }

        String comment = "🎁 Phụ kiện kèm theo: " + accessory +
                "\n💡 LED: " + led +
                "\n✉️ Lời nhắn trong thiệp: " + cardMessage +
                "\n💭 Mong muốn: " + wish;

        CreateOrderRequest req = new CreateOrderRequest();
        req.shippingAddressId = selectedAddressId;
        req.shippingFee = 0;
        req.method = "COD";
        req.comment = comment;
        ArrayList<OrderItem> orderItems = new ArrayList<>();
        for (CartItemDto it : items) {
            orderItems.add(new OrderItem(it.productId, it.quantity));
        }
        req.items = orderItems;

        ordersApi.create(req).enqueue(new Callback<OrderResponse>() {
            @Override public void onResponse(Call<OrderResponse> call, Response<OrderResponse> res) {
                if (res.isSuccessful() && res.body() != null) {
                    String code = res.body().orderCode != null ? res.body().orderCode : "";
                    Toast.makeText(requireContext(), "✅ Đặt hàng thành công! Mã: " + code, Toast.LENGTH_LONG).show();
                    removeAllItemsThenReload(new ArrayList<>(items), 0);
                } else {
                    // hiển thị message chi tiết từ BE (ví dụ: Thiếu địa chỉ giao hàng.)
                    String body = "";
                    try { body = res.errorBody() != null ? res.errorBody().string() : ""; } catch (IOException ignored) {}
                    String msg = "Không thể tạo đơn hàng (" + res.code() + ")";
                    if (!TextUtils.isEmpty(body)) msg += ": " + body;
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                }
            }
            @Override public void onFailure(Call<OrderResponse> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi mạng khi tạo đơn", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String safeText(EditText e) {
        return e != null && e.getText() != null ? e.getText().toString().trim() : "";
    }

    private void removeAllItemsThenReload(List<CartItemDto> list, int idx) {
        if (idx >= list.size()) {
            loadCart();
            return;
        }
        CartItemDto cur = list.get(idx);
        cartApi.removeItem(cur.cartItemId).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> res) {
                removeAllItemsThenReload(list, idx + 1);
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                removeAllItemsThenReload(list, idx + 1);
            }
        });
    }
}
