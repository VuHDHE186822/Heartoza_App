package com.sapphire.heartoza_app.ui.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.CartApi;
import com.sapphire.heartoza_app.data.api.ProductApi;
import com.sapphire.heartoza_app.data.dto.paging.PagedResult;
import com.sapphire.heartoza_app.data.dto.products.ProductDetailDto;
import com.sapphire.heartoza_app.data.dto.products.ProductItemDto;
import com.sapphire.heartoza_app.utils.ImagePicker;
import com.sapphire.heartoza_app.utils.RelatedAdapter;
import com.sapphire.heartoza_app.utils.ThumbsAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailFragment extends Fragment {

    private ImageView ivMain;
    private RecyclerView rvThumbs, rvRelated;
    private TextView tvName, tvSku, tvCategory, tvPrice, tvStock, tvMsg;
    private View btnAdd;
    private int productId;
    private ProductDetailDto product;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        ivMain = v.findViewById(R.id.ivMain);
        rvThumbs = v.findViewById(R.id.rvThumbs);
        rvRelated = v.findViewById(R.id.rvRelated);
        tvName = v.findViewById(R.id.tvName);
        tvSku = v.findViewById(R.id.tvSku);
        tvCategory = v.findViewById(R.id.tvCategory);
        tvPrice = v.findViewById(R.id.tvPrice);
        tvStock = v.findViewById(R.id.tvStock);
        tvMsg = v.findViewById(R.id.tvMsg);
        btnAdd = v.findViewById(R.id.btnAdd);

        if (getArguments() != null) {
            productId = getArguments().getInt("productId", -1);
        }
        if (productId == -1) {
            Toast.makeText(requireContext(), "Thiếu mã sản phẩm", Toast.LENGTH_SHORT).show();
            return;
        }

        btnAdd.setOnClickListener(view -> addToCart());
        loadDetail();
    }

    private void loadDetail() {
        ProductApi api = ApiClient.get(requireContext()).create(ProductApi.class);
        api.getProductDetail(productId, false).enqueue(new Callback<ProductDetailDto>() {
            @Override
            public void onResponse(Call<ProductDetailDto> call, Response<ProductDetailDto> res) {
                if (!res.isSuccessful() || res.body() == null) {
                    showNotFound();
                    return;
                }
                product = res.body();
                bindDetail(product);
                loadRelated(product.categoryId, product.productId);
            }

            @Override
            public void onFailure(Call<ProductDetailDto> call, Throwable t) {
                showError(t);
            }
        });
    }

    private void bindDetail(ProductDetailDto p) {
        tvName.setText(p.name);
        tvSku.setText("SKU: " + (p.sku == null ? "—" : p.sku));
        tvCategory.setText(p.categoryName != null ? p.categoryName : "—");
        tvPrice.setText(String.format("%,.0f đ", p.price != null ? p.price : 0.0));

        boolean out = p.onHand == null || p.onHand <= 0;
        boolean inactive = p.isActive != null && !p.isActive;
        tvStock.setText(p.onHand != null ? (p.onHand + " sản phẩm") : "—");
        tvMsg.setText(out ? "Sản phẩm đã hết hàng" : (inactive ? "Sản phẩm ngừng bán" : ""));
        tvMsg.setVisibility((out || inactive) ? View.VISIBLE : View.GONE);
        btnAdd.setEnabled(!(out || inactive));

        String main = ImagePicker.pickMain(p);
        Glide.with(this)
                .load(main != null ? main : R.drawable.placeholder)
                .into(ivMain);

        if (p.images != null && p.images.size() > 1) {
            rvThumbs.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false));
            rvThumbs.setAdapter(new ThumbsAdapter(p.images, url ->
                    Glide.with(this).load(url != null ? url : R.drawable.placeholder).into(ivMain)
            ));
        }
    }

    private void loadRelated(Integer categoryId, Integer currentId) {
        if (categoryId == null) return;
        ProductApi api = ApiClient.get(requireContext()).create(ProductApi.class);
        api.getProducts(true, categoryId, null).enqueue(new Callback<PagedResult<ProductItemDto>>() {
            @Override
            public void onResponse(Call<PagedResult<ProductItemDto>> call, Response<PagedResult<ProductItemDto>> res) {
                if (!res.isSuccessful() || res.body() == null || res.body().items == null) return;
                List<ProductItemDto> items = new ArrayList<>();
                for (ProductItemDto it : res.body().items) {
                    if (it.productId != null && !it.productId.equals(currentId)) {
                        items.add(it);
                    }
                }

                rvRelated.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false));
                rvRelated.setAdapter(new RelatedAdapter(items, item -> {
                    Bundle args = new Bundle();
                    args.putInt("productId", item.productId);
                    NavController nav = Navigation.findNavController(requireView());
                    nav.navigate(R.id.action_productDetail_self, args);
                }));
            }

            @Override public void onFailure(Call<PagedResult<ProductItemDto>> call, Throwable t) { }
        });
    }

    private void addToCart() {
        if (product == null) return;
        CartApi cart = ApiClient.get(requireContext()).create(CartApi.class);
        cart.addItem(new CartApi.AddCartItemRequest(product.productId, 1)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> res) {
                if (res.isSuccessful()) {
                    Toast.makeText(requireContext(), "Đã thêm vào giỏ", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Không thêm được vào giỏ", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi mạng khi thêm vào giỏ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showNotFound() {
        Toast.makeText(requireContext(), "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
    }

    private void showError(Throwable t) {
        Toast.makeText(requireContext(), "Lỗi tải chi tiết", Toast.LENGTH_SHORT).show();
    }
}
