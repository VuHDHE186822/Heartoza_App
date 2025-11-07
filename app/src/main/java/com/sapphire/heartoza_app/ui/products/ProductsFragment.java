package com.sapphire.heartoza_app.ui.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.ProductApi;
import com.sapphire.heartoza_app.data.dto.paging.PagedResult;
import com.sapphire.heartoza_app.data.dto.products.ProductDto;
import com.sapphire.heartoza_app.data.dto.products.ProductItemDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsFragment extends Fragment {

    private RecyclerView rvProducts;
    private Spinner sortSpinner;
    private ProductAdapter adapter;
    private List<ProductDto> products = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inf.inflate(R.layout.fragment_products, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        rvProducts = v.findViewById(R.id.rvProducts);
        sortSpinner = v.findViewById(R.id.sortSpinner);

        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(products, this::openDetail); // callback nhận ProductDto
        rvProducts.setAdapter(adapter);

        setupSortSpinner();
        loadProducts();
    }

    private void setupSortSpinner() {
        String[] options = {"Mặc định", "Giá tăng dần", "Giá giảm dần"};
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                options
        );
        sortSpinner.setAdapter(spAdapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { applySort(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void loadProducts() {
        ProductApi api = ApiClient.get(requireContext()).create(ProductApi.class);
        // getProducts() hiện trả PagedResult<ProductItemDto>
        api.getProducts(true, null, null).enqueue(new Callback<PagedResult<ProductItemDto>>() {
            @Override
            public void onResponse(Call<PagedResult<ProductItemDto>> call,
                                   Response<PagedResult<ProductItemDto>> res) {
                if (!res.isSuccessful() || res.body() == null || res.body().items == null) {
                    Toast.makeText(requireContext(), "Không tải được danh sách", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Map ProductItemDto -> ProductDto để tái dùng ProductAdapter
                List<ProductDto> mapped = new ArrayList<>();
                for (ProductItemDto it : res.body().items) {
                    if (it == null) continue;
                    ProductDto dto = new ProductDto();
                    dto.productId = (it.productId != null) ? it.productId : 0;
                    dto.name = it.name;
                    dto.price = (it.price != null) ? it.price : 0.0;
                    dto.thumbnailUrl = it.thumbnailUrl != null && !it.thumbnailUrl.trim().isEmpty()
                            ? it.thumbnailUrl
                            : it.imageUrl; // fallback nếu có
                    mapped.add(dto);
                }

                products = mapped;
                adapter.setItems(mapped);
                applySort(sortSpinner.getSelectedItemPosition());
            }

            @Override
            public void onFailure(Call<PagedResult<ProductItemDto>> call, Throwable t) {
                Toast.makeText(requireContext(), "Lỗi kết nối", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applySort(int option) {
        if (products == null || products.isEmpty()) return;
        List<ProductDto> sorted = new ArrayList<>(products);
        if (option == 1) sorted.sort(Comparator.comparingDouble(p -> p.price));
        else if (option == 2) sorted.sort((a, b) -> Double.compare(b.price, a.price));
        adapter.setItems(sorted);
    }

    // Callback đúng kiểu ProductDto
    private void openDetail(ProductDto product) {
        if (product == null || product.productId <= 0) return;
        Bundle args = new Bundle();
        args.putInt("productId", product.productId);
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_products_to_productDetail, args);
    }
}
