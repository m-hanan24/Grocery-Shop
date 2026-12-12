package com.example.groceryshop.adapters;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface ProductActionListener {
        void onProductClick(Product product);
        void onAddToCart(Product product, int quantity);
        void onToggleFavorite(Product product);
        void onRequestEditQuantity(Product product);
        void onRequestDeleteFromList(Product product);
    }

    private final Context context;
    private final List<Product> products = new ArrayList<>();
    private final ProductActionListener listener;
    private final boolean horizontalMode;

    public ProductAdapter(Context context, List<Product> initialProducts,
                          boolean horizontalMode, ProductActionListener listener) {
        this.context = context;
        this.horizontalMode = horizontalMode;
        this.listener = listener;
        if (initialProducts != null) {
            this.products.addAll(initialProducts);
        }
    }

    public void updateProducts(List<Product> newProducts) {
        products.clear();
        if (newProducts != null) {
            products.addAll(newProducts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        if (horizontalMode) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            int widthPx = (int) (176 * context.getResources().getDisplayMetrics().density);
            params.width = widthPx;
            view.setLayoutParams(params);
        }
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        private final ImageView ivProduct;
        private final ImageButton btnFavorite;
        private final ImageButton btnMore;
        private final TextView tvCategory;
        private final TextView tvName;
        private final TextView tvPrice;
        private final MaterialButton btnAddCart;
        private Product boundProduct;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.iv_product_image);
            btnFavorite = itemView.findViewById(R.id.btn_product_favorite);
            btnMore = itemView.findViewById(R.id.btn_product_more);
            tvCategory = itemView.findViewById(R.id.tv_product_category);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            btnAddCart = itemView.findViewById(R.id.btn_add_cart);

            itemView.setOnCreateContextMenuListener(this);
        }

        void bind(Product product) {
            this.boundProduct = product;
            ivProduct.setImageResource(product.getImageResId());
            tvCategory.setText(product.getCategory());
            tvName.setText(product.getName());
            tvPrice.setText(ValidationUtils.formatCurrency(product.getPrice()));
            btnFavorite.setImageResource(product.isFavorite()
                    ? R.drawable.ic_favorite_filled
                    : R.drawable.ic_favorite_border);

            itemView.setOnClickListener(v -> listener.onProductClick(product));
            btnAddCart.setOnClickListener(v -> listener.onAddToCart(product, 1));
            btnFavorite.setOnClickListener(v -> listener.onToggleFavorite(product));
            btnMore.setOnClickListener(v -> showPopupMenu(v, product));
        }

        private void showPopupMenu(View anchor, Product product) {
            PopupMenu popupMenu = new PopupMenu(context, anchor);
            popupMenu.getMenuInflater().inflate(R.menu.menu_product_popup, popupMenu.getMenu());

            MenuItem favItem = popupMenu.getMenu().findItem(R.id.popup_toggle_favorite);
            if (favItem != null) {
                favItem.setTitle(product.isFavorite()
                        ? R.string.action_remove_favorites
                        : R.string.action_add_favorites);
            }

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.popup_view_details) {
                    listener.onProductClick(product);
                    return true;
                } else if (itemId == R.id.popup_add_to_cart) {
                    listener.onAddToCart(product, 1);
                    return true;
                } else if (itemId == R.id.popup_toggle_favorite) {
                    listener.onToggleFavorite(product);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            if (boundProduct == null) return;
            menu.setHeaderTitle(boundProduct.getName());
            MenuInflater inflater = new MenuInflater(context);
            inflater.inflate(R.menu.menu_cart_context, menu);

            MenuItem details = menu.findItem(R.id.ctx_view_details);
            MenuItem editQty = menu.findItem(R.id.ctx_edit_quantity);
            MenuItem deleteItem = menu.findItem(R.id.ctx_delete_item);

            if (details != null) {
                details.setOnMenuItemClickListener(item -> {
                    listener.onProductClick(boundProduct);
                    return true;
                });
            }
            if (editQty != null) {
                editQty.setOnMenuItemClickListener(item -> {
                    listener.onRequestEditQuantity(boundProduct);
                    return true;
                });
            }
            if (deleteItem != null) {
                deleteItem.setOnMenuItemClickListener(item -> {
                    listener.onRequestDeleteFromList(boundProduct);
                    return true;
                });
            }
        }
    }
}
