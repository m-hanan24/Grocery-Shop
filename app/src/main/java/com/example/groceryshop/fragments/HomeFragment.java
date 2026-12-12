package com.example.groceryshop.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.activities.AllProductsActivity;
import com.example.groceryshop.activities.DashboardActivity;
import com.example.groceryshop.adapters.ProductAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Category;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ProductInteractionHelper;
import com.example.groceryshop.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ProductAdapter featuredAdapter;
    private ProductAdapter popularAdapter;
    private ProductAdapter allProductsAdapter;
    private EditText etSearch;
    private TextView tvPopularHeader;
    private TextView tvAllProductsHeader;
    private TextView tvEmpty;
    private RecyclerView rvPopular;
    private RecyclerView rvAllProducts;
    private GridLayout gridCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        TextView tvWelcome = view.findViewById(R.id.tv_home_welcome);
        tvWelcome.setText(R.string.home_welcome_heading);

        MaterialButton btnSeeAll = view.findViewById(R.id.btn_home_see_all);
        btnSeeAll.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AllProductsActivity.class)));

        etSearch = view.findViewById(R.id.et_home_search);
        gridCategories = view.findViewById(R.id.grid_home_categories);
        tvPopularHeader = view.findViewById(R.id.tv_popular_header);
        tvAllProductsHeader = view.findViewById(R.id.tv_all_products_header);
        tvEmpty = view.findViewById(R.id.tv_home_empty);

        RecyclerView rvFeatured = view.findViewById(R.id.rv_featured_products);
        rvPopular = view.findViewById(R.id.rv_popular_products);
        rvAllProducts = view.findViewById(R.id.rv_all_products_home);

        ProductInteractionHelper helper = new ProductInteractionHelper(requireContext(), () -> {
            refreshData();
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).refreshAllTabsAndBadge();
            }
        });

        // Horizontal Featured Products RecyclerView
        featuredAdapter = new ProductAdapter(requireContext(), null, true, helper);
        rvFeatured.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvFeatured.setNestedScrollingEnabled(false);
        rvFeatured.setHasFixedSize(false);
        rvFeatured.setFocusable(false);
        rvFeatured.setAdapter(featuredAdapter);

        int gridSpan = getResources().getInteger(R.integer.product_grid_span);

        // Non-scrolling vertical GridLayoutManagers ensure NestedScrollView handles all vertical scrolling
        popularAdapter = new ProductAdapter(requireContext(), null, false, helper);
        rvPopular.setLayoutManager(createNonScrollingGridLayoutManager(gridSpan));
        rvPopular.setNestedScrollingEnabled(false);
        rvPopular.setHasFixedSize(false);
        rvPopular.setFocusable(false);
        rvPopular.setAdapter(popularAdapter);

        allProductsAdapter = new ProductAdapter(requireContext(), null, false, helper);
        rvAllProducts.setLayoutManager(createNonScrollingGridLayoutManager(gridSpan));
        rvAllProducts.setNestedScrollingEnabled(false);
        rvAllProducts.setHasFixedSize(false);
        rvAllProducts.setFocusable(false);
        rvAllProducts.setAdapter(allProductsAdapter);

        populateCategoryGrid();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadProductSections(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        refreshData();
    }

    private GridLayoutManager createNonScrollingGridLayoutManager(int spanCount) {
        return new GridLayoutManager(requireContext(), spanCount) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        };
    }

    private void populateCategoryGrid() {
        gridCategories.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        List<Category> categories = dbHelper.getCategoriesWithCounts(false);

        for (Category category : categories) {
            View tile = inflater.inflate(R.layout.item_grid_category, gridCategories, false);
            ImageView ivIcon = tile.findViewById(R.id.iv_grid_cat_icon);
            TextView tvName = tile.findViewById(R.id.tv_grid_cat_name);
            ivIcon.setImageResource(category.getIconResId());
            tvName.setText(category.getName());

            tile.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AllProductsActivity.class);
                intent.putExtra(AllProductsActivity.EXTRA_CATEGORY, category.getName());
                startActivity(intent);
            });
            gridCategories.addView(tile);
        }
    }

    public void refreshData() {
        if (!isAdded() || dbHelper == null) return;
        String email = sessionManager.getUserEmail();
        featuredAdapter.updateProducts(dbHelper.getFeaturedProducts(email));
        String query = etSearch != null && etSearch.getText() != null
                ? etSearch.getText().toString()
                : "";
        loadProductSections(query);
    }

    private void loadProductSections(String query) {
        String email = sessionManager.getUserEmail();
        List<Product> allMatching = dbHelper.searchProducts(query, email);
        allProductsAdapter.updateProducts(allMatching);

        if (query.trim().isEmpty()) {
            List<Product> popularSlice = new ArrayList<>();
            for (Product product : allMatching) {
                if (!product.isFeatured()) {
                    popularSlice.add(product);
                }
                if (popularSlice.size() == 4) {
                    break;
                }
            }
            popularAdapter.updateProducts(popularSlice);
            tvPopularHeader.setVisibility(popularSlice.isEmpty() ? View.GONE : View.VISIBLE);
            rvPopular.setVisibility(popularSlice.isEmpty() ? View.GONE : View.VISIBLE);
            tvAllProductsHeader.setText(getString(R.string.section_all_products) + " (" + allMatching.size() + ")");
        } else {
            tvPopularHeader.setVisibility(View.GONE);
            rvPopular.setVisibility(View.GONE);
            tvAllProductsHeader.setText(getString(R.string.section_all_products) + " (" + allMatching.size() + ")");
        }

        rvAllProducts.setVisibility(allMatching.isEmpty() ? View.GONE : View.VISIBLE);
        tvEmpty.setVisibility(allMatching.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
}
