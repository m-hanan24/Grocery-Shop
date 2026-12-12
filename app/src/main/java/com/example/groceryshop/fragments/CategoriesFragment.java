package com.example.groceryshop.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.activities.DashboardActivity;
import com.example.groceryshop.adapters.CategoryAdapter;
import com.example.groceryshop.adapters.ProductAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ProductInteractionHelper;
import com.example.groceryshop.utils.SessionManager;

import java.util.List;

public class CategoriesFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private TextView tvCategoryTitle;
    private TextView tvEmpty;
    private String selectedCategory = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categories, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        tvCategoryTitle = view.findViewById(R.id.tv_selected_category_title);
        tvEmpty = view.findViewById(R.id.tv_category_empty);

        RecyclerView rvCategories = view.findViewById(R.id.rv_categories_list);
        RecyclerView rvProducts = view.findViewById(R.id.rv_category_products);

        categoryAdapter = new CategoryAdapter(
                requireContext(),
                dbHelper.getCategoriesWithCounts(true),
                selectedCategory,
                category -> {
                    selectedCategory = category.getName();
                    refreshData();
                }
        );
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);

        ProductInteractionHelper helper = new ProductInteractionHelper(requireContext(), () -> {
            refreshData();
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).refreshAllTabsAndBadge();
            }
        });

        int gridSpan = getResources().getInteger(R.integer.product_grid_span);
        productAdapter = new ProductAdapter(requireContext(), null, false, helper);
        rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), gridSpan));
        rvProducts.setAdapter(productAdapter);

        refreshData();
    }

    public void selectCategory(String categoryName) {
        this.selectedCategory = categoryName != null ? categoryName : "All";
        if (categoryAdapter != null) {
            categoryAdapter.setSelectedCategoryName(this.selectedCategory);
        }
        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || dbHelper == null) return;
        List<Product> products = dbHelper.getProductsByCategory(selectedCategory, sessionManager.getUserEmail());
        productAdapter.updateProducts(products);
        tvCategoryTitle.setText(selectedCategory.equalsIgnoreCase("All")
                ? getString(R.string.section_all_products)
                : selectedCategory + " (" + products.size() + ")");
        tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
}
