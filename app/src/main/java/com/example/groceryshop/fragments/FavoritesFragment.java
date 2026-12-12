package com.example.groceryshop.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.activities.DashboardActivity;
import com.example.groceryshop.adapters.ProductAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ProductInteractionHelper;
import com.example.groceryshop.utils.SessionManager;

import java.util.List;

public class FavoritesFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ProductAdapter productAdapter;
    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        rvFavorites = view.findViewById(R.id.rv_favorites_products);
        layoutEmpty = view.findViewById(R.id.layout_favorites_empty);

        ProductInteractionHelper helper = new ProductInteractionHelper(requireContext(), () -> {
            refreshData();
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).refreshAllTabsAndBadge();
            }
        });

        int gridSpan = getResources().getInteger(R.integer.product_grid_span);
        productAdapter = new ProductAdapter(requireContext(), null, false, helper);
        rvFavorites.setLayoutManager(new GridLayoutManager(requireContext(), gridSpan));
        rvFavorites.setAdapter(productAdapter);

        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || dbHelper == null) return;
        List<Product> favorites = dbHelper.getFavoriteProducts(sessionManager.getUserEmail());
        productAdapter.updateProducts(favorites);
        boolean isEmpty = favorites.isEmpty();
        rvFavorites.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
}
