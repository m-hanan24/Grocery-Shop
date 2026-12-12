package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.R;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class CheckoutActivity extends BaseMenuActivity {

    private DatabaseHelper dbHelper;
    private ScrollView scrollForm;
    private LinearLayout layoutSuccess;
    private TextInputLayout tilAddress;
    private TextInputEditText etAddress;
    private RadioGroup rgPayment;
    private TextView tvSuccessMsg;
    private double grandTotal = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_checkout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        scrollForm = findViewById(R.id.scroll_checkout_form);
        layoutSuccess = findViewById(R.id.layout_order_success);
        tilAddress = findViewById(R.id.til_checkout_address);
        etAddress = findViewById(R.id.et_checkout_address);
        rgPayment = findViewById(R.id.rg_payment_method);
        tvSuccessMsg = findViewById(R.id.tv_order_success_msg);

        TextView tvItemsList = findViewById(R.id.tv_checkout_items_list);
        TextView tvSubtotal = findViewById(R.id.tv_checkout_subtotal);
        TextView tvDelivery = findViewById(R.id.tv_checkout_delivery);
        TextView tvTotal = findViewById(R.id.tv_checkout_total);

        MaterialButton btnPlaceOrder = findViewById(R.id.btn_place_order);
        MaterialButton btnViewOrders = findViewById(R.id.btn_success_view_orders);
        MaterialButton btnContinue = findViewById(R.id.btn_success_continue);

        List<CartItem> cartItems = dbHelper.getCartItems(sessionManager.getUserEmail());
        if (cartItems.isEmpty()) {
            finish();
            return;
        }

        StringBuilder summaryBuilder = new StringBuilder();
        double subtotal = 0.0;
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            subtotal += item.getLineTotal();
            if (i > 0) summaryBuilder.append("\n");
            summaryBuilder.append(item.getQuantity())
                    .append("x ")
                    .append(item.getProduct().getName())
                    .append(" — ")
                    .append(ValidationUtils.formatCurrency(item.getLineTotal()));
        }
        double delivery = DatabaseHelper.DELIVERY_FEE;
        grandTotal = subtotal + delivery;

        tvItemsList.setText(summaryBuilder.toString());
        tvSubtotal.setText(ValidationUtils.formatCurrency(subtotal));
        tvDelivery.setText(ValidationUtils.formatCurrency(delivery));
        tvTotal.setText(ValidationUtils.formatCurrency(grandTotal));

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
        btnViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(CheckoutActivity.this, OrdersActivity.class);
            startActivity(intent);
            finish();
        });
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(CheckoutActivity.this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void placeOrder() {
        tilAddress.setError(null);
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";
        if (!ValidationUtils.isNonEmpty(address)) {
            tilAddress.setError(getString(R.string.err_empty_address));
            etAddress.requestFocus();
            return;
        }

        int selectedId = rgPayment.getCheckedRadioButtonId();
        RadioButton selectedRadio = findViewById(selectedId);
        String paymentMethod = selectedRadio != null
                ? selectedRadio.getText().toString()
                : getString(R.string.payment_cash);

        long orderId = dbHelper.placeOrder(sessionManager.getUserEmail(), address, paymentMethod);
        if (orderId != -1) {
            scrollForm.setVisibility(View.GONE);
            layoutSuccess.setVisibility(View.VISIBLE);
            tvSuccessMsg.setText(getString(
                    R.string.order_placed_message,
                    (int) orderId,
                    ValidationUtils.formatCurrency(grandTotal)
            ));
        } else {
            Toast.makeText(this, R.string.empty_cart_title, Toast.LENGTH_SHORT).show();
        }
    }
}
