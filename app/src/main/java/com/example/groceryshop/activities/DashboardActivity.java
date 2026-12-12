package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.R;
import com.example.groceryshop.adapters.DashboardPagerAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.fragments.CategoriesFragment;
import com.example.groceryshop.fragments.FavoritesFragment;
import com.example.groceryshop.fragments.HomeFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DashboardActivity extends BaseMenuActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TextView tvCartBadge;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_dashboard);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.cd_open_drawer,
                R.string.cd_open_drawer
        );
        toggle.getDrawerArrowDrawable().setColor(getColor(R.color.white));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Populate Drawer Header
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tv_nav_user_name);
        TextView tvNavEmail = headerView.findViewById(R.id.tv_nav_user_email);
        tvNavName.setText(sessionManager.getUserName());
        tvNavEmail.setText(sessionManager.getUserEmail());

        // Toolbar Profile & Cart Badge
        ImageButton btnProfile = findViewById(R.id.btn_toolbar_profile);
        FrameLayout btnCart = findViewById(R.id.btn_toolbar_cart);
        tvCartBadge = findViewById(R.id.tv_cart_badge);

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class)));
        btnCart.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, CartActivity.class)));

        // TabLayout + ViewPager2 (Home, Categories, Favorites)
        TabLayout tabLayout = findViewById(R.id.tab_layout_dashboard);
        viewPager = findViewById(R.id.view_pager_dashboard);
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case DashboardPagerAdapter.TAB_CATEGORIES:
                    tab.setText(R.string.tab_categories);
                    break;
                case DashboardPagerAdapter.TAB_FAVORITES:
                    tab.setText(R.string.tab_favorites);
                    break;
                case DashboardPagerAdapter.TAB_HOME:
                default:
                    tab.setText(R.string.tab_home);
                    break;
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                refreshAllTabsAndBadge();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (viewPager.getCurrentItem() != DashboardPagerAdapter.TAB_HOME) {
                    viewPager.setCurrentItem(DashboardPagerAdapter.TAB_HOME, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        updateCartBadge();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAllTabsAndBadge();
    }

    public void refreshAllTabsAndBadge() {
        updateCartBadge();
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof HomeFragment) {
                ((HomeFragment) fragment).refreshData();
            } else if (fragment instanceof CategoriesFragment) {
                ((CategoriesFragment) fragment).refreshData();
            } else if (fragment instanceof FavoritesFragment) {
                ((FavoritesFragment) fragment).refreshData();
            }
        }
    }

    private void updateCartBadge() {
        int count = dbHelper.getCartItemCount(sessionManager.getUserEmail());
        if (count > 0) {
            tvCartBadge.setVisibility(View.VISIBLE);
            tvCartBadge.setText(count > 99 ? "99+" : String.valueOf(count));
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        drawerLayout.closeDrawer(GravityCompat.START);

        if (id == R.id.nav_home) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_HOME, true);
        } else if (id == R.id.nav_all_products) {
            startActivity(new Intent(this, AllProductsActivity.class));
        } else if (id == R.id.nav_categories) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_CATEGORIES, true);
        } else if (id == R.id.nav_cart) {
            startActivity(new Intent(this, CartActivity.class));
        } else if (id == R.id.nav_orders) {
            startActivity(new Intent(this, OrdersActivity.class));
        } else if (id == R.id.nav_favorites) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_FAVORITES, true);
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            confirmLogout();
        }
        return true;
    }
}
