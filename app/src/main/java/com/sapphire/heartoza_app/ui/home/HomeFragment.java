package com.sapphire.heartoza_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.activity.LoginActivity;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.core.TokenStore;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.api.ProductApi;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;
import com.sapphire.heartoza_app.data.dto.auth.RefreshRequest;
import com.sapphire.heartoza_app.data.dto.products.ProductDto;
import com.sapphire.heartoza_app.ui.products.ProductAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView productList;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        productList = v.findViewById(R.id.productList);
        Button btnGoProducts = v.findViewById(R.id.btnGoProducts);
        Button btnGoCart = v.findViewById(R.id.btnGoCart);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        // --- RecyclerView ---
        productList.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            Bundle args = new Bundle();
            args.putInt("productId", product.productId);
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_products_to_productDetail, args);
        });
        productList.setAdapter(productAdapter);

        // --- Button actions ---
        btnGoProducts.setOnClickListener(vw ->
                Navigation.findNavController(vw).navigate(R.id.productsFragment)
        );

        btnGoCart.setOnClickListener(vw ->
                Navigation.findNavController(vw).navigate(R.id.cartFragment)
        );

        btnLogout.setOnClickListener(vw -> {
            try {
                doLogout();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        // --- Load data ---
        loadTopProducts();
    }

    /* -------------------- Load sản phẩm -------------------- */
    private void loadTopProducts() {
        ProductApi api = ApiClient.get(requireContext()).create(ProductApi.class);
        api.getTopSelling(5).enqueue(new Callback<List<ProductDto>>() {
            @Override
            public void onResponse(Call<List<ProductDto>> call, Response<List<ProductDto>> res) {
                if (res.isSuccessful() && res.body() != null) {
                    productAdapter.setItems(res.body());
                } else {
                    Toast.makeText(requireContext(), "Không tải được sản phẩm", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ProductDto>> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi sản phẩm: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /* -------------------- Logout thật -------------------- */
    private void doLogout() throws Exception {
        TokenStore ts = new TokenStore(requireContext());
        String refreshToken = ts.getRefreshToken();
        AuthApi api = ApiClient.get(requireContext()).create(AuthApi.class);

        api.logout(new RefreshRequest(refreshToken))
                .enqueue(new Callback<MessageResponse>() {
                    @Override
                    public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                        // Xoá token local dù API có trả gì đi nữa
                        ts.clear();
                        Toast.makeText(requireContext(),
                                res.isSuccessful() ?
                                        (res.body() != null ? res.body().message : "Đã đăng xuất.") :
                                        "Đăng xuất thất bại (" + res.code() + ")",
                                Toast.LENGTH_SHORT).show();

                        // Quay về Login
                        Intent i = new Intent(requireContext(), LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    }

                    @Override
                    public void onFailure(Call<MessageResponse> call, Throwable t) {
                        // Vẫn xoá token để đảm bảo logout local
                        ts.clear();
                        Toast.makeText(requireContext(), "Đã đăng xuất (offline)", Toast.LENGTH_SHORT).show();

                        Intent i = new Intent(requireContext(), LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    }
                });
    }
}
