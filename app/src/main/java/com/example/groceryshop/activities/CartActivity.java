package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.adapters.CartAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CartActivity extends BaseMenuActivity implements CartAdapter.CartActionListener {

    private DatabaseHelper dbHelper;
    private CartAdapter cartAdapter;
    private RecyclerView rvCart;
    private LinearLayout layoutEmpty;
    private MaterialCardView cardSummary;
    private TextView tvSubtotal;
    private TextView tvDelivery;
    private TextView tvGrandTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_cart);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvCart = findViewById(R.id.rv_cart_items);
        layoutEmpty = findViewById(R.id.layout_cart_empty);
        cardSummary = findViewById(R.id.card_cart_summary);
        tvSubtotal = findViewById(R.id.tv_cart_subtotal);
        tvDelivery = findViewById(R.id.tv_cart_delivery);
        tvGrandTotal = findViewById(R.id.tv_cart_grand_total);

        MaterialButton btnShopNow = findViewById(R.id.btn_cart_shop_now);
        MaterialButton btnCheckout = findViewById(R.id.btn_proceed_checkout);

        cartAdapter = new CartAdapter(this, null, this);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(cartAdapter);
        registerForContextMenu(rvCart);

        btnShopNow.setOnClickListener(v -> finish());
        btnCheckout.setOnClickListener(v -> {
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });

        refreshCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCart();
    }

    private void refreshCart() {
        String email = sessionManager.getUserEmail();
        List<CartItem> items = dbHelper.getCartItems(email);
        cartAdapter.updateCartItems(items);

        boolean isEmpty = items.isEmpty();
        rvCart.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        cardSummary.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        double subtotal = dbHelper.getCartSubtotal(email);
        double delivery = isEmpty ? 0.0 : DatabaseHelper.DELIVERY_FEE;
        double grandTotal = subtotal + delivery;

        tvSubtotal.setText(ValidationUtils.formatCurrency(subtotal));
        tvDelivery.setText(ValidationUtils.formatCurrency(delivery));
        tvGrandTotal.setText(ValidationUtils.formatCurrency(grandTotal));
    }

    @Override
    public void onIncreaseQuantity(CartItem item) {
        dbHelper.updateCartQuantity(item.getCartId(), item.getQuantity() + 1);
        refreshCart();
    }

    @Override
    public void onDecreaseQuantity(CartItem item) {
        int nextQty = item.getQuantity() - 1;
        if (nextQty <= 0) {
            onDeleteCartItem(item);
        } else {
            dbHelper.updateCartQuantity(item.getCartId(), nextQty);
            refreshCart();
        }
    }

    @Override
    public void onDeleteCartItem(CartItem item) {
        String name = item.getProduct() != null ? item.getProduct().getName() : "Item";
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_msg, name))
                .setPositiveButton(R.string.action_delete_item, (dialog, which) -> {
                    dbHelper.removeFromCart(item.getCartId());
                    Toast.makeText(this, R.string.msg_item_removed, Toast.LENGTH_SHORT).show();
                    refreshCart();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onEditCartQuantity(CartItem item) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(item.getQuantity()));
        input.setSelection(input.getText().length());

        FrameLayout container = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_edit_qty_title)
                .setView(container)
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    int qty = item.getQuantity();
                    try {
                        qty = Integer.parseInt(raw);
                    } catch (NumberFormatException ignored) {
                    }
                    dbHelper.updateCartQuantity(item.getCartId(), qty);
                    Toast.makeText(this, R.string.msg_quantity_updated, Toast.LENGTH_SHORT).show();
                    refreshCart();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onViewProductDetails(CartItem item) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, item.getProductId());
        startActivity(intent);
    }
}
