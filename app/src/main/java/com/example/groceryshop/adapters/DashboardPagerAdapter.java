package com.example.groceryshop.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.groceryshop.fragments.CategoriesFragment;
import com.example.groceryshop.fragments.FavoritesFragment;
import com.example.groceryshop.fragments.HomeFragment;

public class DashboardPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_HOME = 0;
    public static final int TAB_CATEGORIES = 1;
    public static final int TAB_FAVORITES = 2;

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_CATEGORIES:
                return new CategoriesFragment();
            case TAB_FAVORITES:
                return new FavoritesFragment();
            case TAB_HOME:
            default:
                return new HomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
