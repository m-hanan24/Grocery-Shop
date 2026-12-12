package com.example.groceryshop.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.adapters.CategoryAdapter;
import com.example.groceryshop.adapters.ProductAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ProductInteractionHelper;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class AllProductsActivity extends BaseMenuActivity {

    public static final String EXTRA_CATEGORY = "extra_category";

    private DatabaseHelper dbHelper;
    private ProductAdapter productAdapter;
    private EditText etSearch;
    private TextView tvEmpty;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_products);

        dbHelper = DatabaseHelper.getInstance(this);
        String extraCat = getIntent().getStringExtra(EXTRA_CATEGORY);
        if (extraCat != null && !extraCat.trim().isEmpty()) {
            selectedCategory = extraCat;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar_all_products);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etSearch = findViewById(R.id.et_all_products_search);
        tvEmpty = findViewById(R.id.tv_all_products_empty);

        RecyclerView rvCategories = findViewById(R.id.rv_all_categories_filter);
        RecyclerView rvProducts = findViewById(R.id.rv_all_products_grid);

        CategoryAdapter categoryAdapter = new CategoryAdapter(
                this,
                dbHelper.getCategoriesWithCounts(true),
                selectedCategory,
                category -> {
                    selectedCategory = category.getName();
                    refreshList();
                }
        );
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);

        ProductInteractionHelper helper = new ProductInteractionHelper(this, this::refreshList);
        int span = getResources().getInteger(R.integer.product_grid_span);
        productAdapter = new ProductAdapter(this, null, false, helper);
        rvProducts.setLayoutManager(new GridLayoutManager(this, span));
        rvProducts.setAdapter(productAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        refreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";
        List<Product> products = dbHelper.searchProductsInCategory(
                query, selectedCategory, sessionManager.getUserEmail()
        );
        productAdapter.updateProducts(products);
        tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
