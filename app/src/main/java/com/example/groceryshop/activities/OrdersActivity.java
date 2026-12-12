package com.example.groceryshop.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.adapters.OrderAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Order;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class OrdersActivity extends BaseMenuActivity {

    private DatabaseHelper dbHelper;
    private OrderAdapter orderAdapter;
    private RecyclerView rvOrders;
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_orders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvOrders = findViewById(R.id.rv_orders);
        layoutEmpty = findViewById(R.id.layout_orders_empty);

        orderAdapter = new OrderAdapter(this, null, this::showOrderDetailsDialog);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(orderAdapter);

        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = dbHelper.getOrdersForUser(sessionManager.getUserEmail());
        orderAdapter.updateOrders(orders);
        boolean isEmpty = orders.isEmpty();
        rvOrders.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void showOrderDetailsDialog(Order order) {
        String message = "Date: " + order.getOrderDate()
                + "\nStatus: " + order.getStatus()
                + "\nPayment: " + order.getPaymentMethod()
                + "\nDelivery: " + order.getDeliveryAddress()
                + "\n\nItems:\n" + order.getItemsSummary()
                + "\n\nTotal: " + ValidationUtils.formatCurrency(order.getTotalAmount());

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.order_number, order.getOrderId()))
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
