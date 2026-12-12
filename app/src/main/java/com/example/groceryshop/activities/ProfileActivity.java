package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.example.R;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.User;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends BaseMenuActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvHeaderName = findViewById(R.id.tv_profile_header_name);
        TextView tvName = findViewById(R.id.tv_profile_name);
        TextView tvEmail = findViewById(R.id.tv_profile_email);
        MaterialButton btnOrders = findViewById(R.id.btn_profile_orders);
        MaterialButton btnLogout = findViewById(R.id.btn_profile_logout);

        String email = sessionManager.getUserEmail();
        String name = sessionManager.getUserName();

        User user = DatabaseHelper.getInstance(this).getUserByEmail(email);
        if (user != null) {
            name = user.getName();
            email = user.getEmail();
        }

        tvHeaderName.setText(name);
        tvName.setText(name);
        tvEmail.setText(email);

        btnOrders.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, OrdersActivity.class)));

        btnLogout.setOnClickListener(v -> confirmLogout());
    }
}
