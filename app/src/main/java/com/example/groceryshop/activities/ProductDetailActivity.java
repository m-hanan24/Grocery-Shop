package com.example.groceryshop.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.R;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class ProductDetailActivity extends BaseMenuActivity {

    public static final String EXTRA_PRODUCT_ID = "extra_product_id";

    private DatabaseHelper dbHelper;
    private Product product;
    private int quantity = 1;
    private TextView tvQuantity;
    private ImageButton btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = DatabaseHelper.getInstance(this);
        int productId = getIntent().getIntExtra(EXTRA_PRODUCT_ID, -1);
        product = dbHelper.getProductById(productId, sessionManager.getUserEmail());
        if (product == null) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageView ivImage = findViewById(R.id.iv_detail_image);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvStock = findViewById(R.id.tv_detail_stock);
        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvPrice = findViewById(R.id.tv_detail_price);
        TextView tvDescription = findViewById(R.id.tv_detail_description);
        tvQuantity = findViewById(R.id.tv_detail_quantity);
        btnFavorite = findViewById(R.id.btn_detail_favorite);

        ImageButton btnMinus = findViewById(R.id.btn_detail_minus);
        ImageButton btnPlus = findViewById(R.id.btn_detail_plus);
        MaterialButton btnAddToCart = findViewById(R.id.btn_detail_add_to_cart);

        ivImage.setImageResource(product.getImageResId());
        tvCategory.setText(product.getCategory());
        tvName.setText(product.getName());
        tvPrice.setText(ValidationUtils.formatCurrency(product.getPrice()));
        tvDescription.setText(product.getDescription());

        if (product.getStockQuantity() > 0) {
            tvStock.setText(getString(R.string.label_in_stock, product.getStockQuantity()));
        } else {
            tvStock.setText(R.string.label_out_of_stock);
            btnAddToCart.setEnabled(false);
        }

        updateFavoriteIcon();
        updateQuantityDisplay();

        btnFavorite.setOnClickListener(v -> {
            boolean nowFav = dbHelper.toggleFavorite(product.getId(), sessionManager.getUserEmail());
            product.setFavorite(nowFav);
            updateFavoriteIcon();
            Toast.makeText(
                    this,
                    getString(nowFav ? R.string.msg_added_favorite : R.string.msg_removed_favorite, product.getName()),
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityDisplay();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (quantity < Math.max(1, product.getStockQuantity())) {
                quantity++;
                updateQuantityDisplay();
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            dbHelper.addToCart(product.getId(), quantity, sessionManager.getUserEmail());
            Toast.makeText(
                    this,
                    getString(R.string.msg_added_to_cart, quantity + "x " + product.getName()),
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void updateQuantityDisplay() {
        tvQuantity.setText(String.valueOf(quantity));
    }

    private void updateFavoriteIcon() {
        btnFavorite.setImageResource(product.isFavorite()
                ? R.drawable.ic_favorite_filled
                : R.drawable.ic_favorite_border);
    }
}
