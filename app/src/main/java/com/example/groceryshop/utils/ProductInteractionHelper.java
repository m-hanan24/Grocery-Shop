package com.example.groceryshop.utils;

import android.content.Context;
import android.content.Intent;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.R;
import com.example.groceryshop.activities.ProductDetailActivity;
import com.example.groceryshop.adapters.ProductAdapter;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.models.Product;

public class ProductInteractionHelper implements ProductAdapter.ProductActionListener {

    private final Context context;
    private final DatabaseHelper dbHelper;
    private final SessionManager sessionManager;
    private final Runnable onDataChanged;

    public ProductInteractionHelper(Context context, Runnable onDataChanged) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
        this.sessionManager = new SessionManager(context);
        this.onDataChanged = onDataChanged;
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(context, ProductDetailActivity.class);
        intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.getId());
        context.startActivity(intent);
    }

    @Override
    public void onAddToCart(Product product, int quantity) {
        dbHelper.addToCart(product.getId(), quantity, sessionManager.getUserEmail());
        Toast.makeText(
                context,
                context.getString(R.string.msg_added_to_cart, product.getName()),
                Toast.LENGTH_SHORT
        ).show();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    @Override
    public void onToggleFavorite(Product product) {
        boolean isNowFav = dbHelper.toggleFavorite(product.getId(), sessionManager.getUserEmail());
        product.setFavorite(isNowFav);
        Toast.makeText(
                context,
                context.getString(
                        isNowFav ? R.string.msg_added_favorite : R.string.msg_removed_favorite,
                        product.getName()
                ),
                Toast.LENGTH_SHORT
        ).show();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    @Override
    public void onRequestEditQuantity(Product product) {
        EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText("1");
        input.setSelection(input.getText().length());

        FrameLayout container = new FrameLayout(context);
        int pad = (int) (20 * context.getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new AlertDialog.Builder(context)
                .setTitle(R.string.dialog_edit_qty_title)
                .setMessage(product.getName() + " — Enter quantity to add to cart:")
                .setView(container)
                .setPositiveButton(R.string.btn_add_to_cart_full, (dialog, which) -> {
                    String raw = input.getText().toString().trim();
                    int qty = 1;
                    try {
                        qty = Integer.parseInt(raw);
                    } catch (NumberFormatException ignored) {
                    }
                    if (qty < 1) qty = 1;
                    onAddToCart(product, qty);
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onRequestDeleteFromList(Product product) {
        String email = sessionManager.getUserEmail();
        boolean removedSomething = false;

        if (dbHelper.isFavorite(product.getId(), email)) {
            dbHelper.setFavorite(product.getId(), email, false);
            removedSomething = true;
        }
        for (CartItem item : dbHelper.getCartItems(email)) {
            if (item.getProductId() == product.getId()) {
                dbHelper.removeFromCart(item.getCartId());
                removedSomething = true;
            }
        }

        if (removedSomething) {
            Toast.makeText(context, R.string.msg_item_removed, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, product.getName() + " is not in Favorites or Cart.", Toast.LENGTH_SHORT).show();
        }
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
