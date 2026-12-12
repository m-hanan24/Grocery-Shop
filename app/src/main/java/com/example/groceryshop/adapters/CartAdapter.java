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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface CartActionListener {
        void onIncreaseQuantity(CartItem item);
        void onDecreaseQuantity(CartItem item);
        void onDeleteCartItem(CartItem item);
        void onEditCartQuantity(CartItem item);
        void onViewProductDetails(CartItem item);
    }

    private final Context context;
    private final List<CartItem> cartItems = new ArrayList<>();
    private final CartActionListener listener;

    public CartAdapter(Context context, List<CartItem> initialItems, CartActionListener listener) {
        this.context = context;
        this.listener = listener;
        if (initialItems != null) {
            this.cartItems.addAll(initialItems);
        }
    }

    public void updateCartItems(List<CartItem> newItems) {
        cartItems.clear();
        if (newItems != null) {
            cartItems.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(cartItems.get(position));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        private final ImageView ivProduct;
        private final TextView tvName;
        private final TextView tvUnitPrice;
        private final TextView tvQuantity;
        private final TextView tvLineTotal;
        private final ImageButton btnMinus;
        private final ImageButton btnPlus;
        private final ImageButton btnDelete;
        private CartItem boundItem;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.iv_cart_product_image);
            tvName = itemView.findViewById(R.id.tv_cart_product_name);
            tvUnitPrice = itemView.findViewById(R.id.tv_cart_unit_price);
            tvQuantity = itemView.findViewById(R.id.tv_cart_quantity);
            tvLineTotal = itemView.findViewById(R.id.tv_cart_line_total);
            btnMinus = itemView.findViewById(R.id.btn_cart_minus);
            btnPlus = itemView.findViewById(R.id.btn_cart_plus);
            btnDelete = itemView.findViewById(R.id.btn_cart_delete);

            itemView.setOnCreateContextMenuListener(this);
        }

        void bind(CartItem item) {
            this.boundItem = item;
            if (item.getProduct() != null) {
                ivProduct.setImageResource(item.getProduct().getImageResId());
                tvName.setText(item.getProduct().getName());
                tvUnitPrice.setText(ValidationUtils.formatCurrency(item.getProduct().getPrice()) + " each");
            }
            tvQuantity.setText(String.valueOf(item.getQuantity()));
            tvLineTotal.setText(ValidationUtils.formatCurrency(item.getLineTotal()));

            itemView.setOnClickListener(v -> listener.onViewProductDetails(item));
            btnPlus.setOnClickListener(v -> listener.onIncreaseQuantity(item));
            btnMinus.setOnClickListener(v -> listener.onDecreaseQuantity(item));
            btnDelete.setOnClickListener(v -> listener.onDeleteCartItem(item));
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            if (boundItem == null || boundItem.getProduct() == null) return;
            menu.setHeaderTitle(boundItem.getProduct().getName());
            MenuInflater inflater = new MenuInflater(context);
            inflater.inflate(R.menu.menu_cart_context, menu);

            MenuItem details = menu.findItem(R.id.ctx_view_details);
            MenuItem editQty = menu.findItem(R.id.ctx_edit_quantity);
            MenuItem delete = menu.findItem(R.id.ctx_delete_item);

            if (details != null) {
                details.setOnMenuItemClickListener(m -> {
                    listener.onViewProductDetails(boundItem);
                    return true;
                });
            }
            if (editQty != null) {
                editQty.setOnMenuItemClickListener(m -> {
                    listener.onEditCartQuantity(boundItem);
                    return true;
                });
            }
            if (delete != null) {
                delete.setOnMenuItemClickListener(m -> {
                    listener.onDeleteCartItem(boundItem);
                    return true;
                });
            }
        }
    }
}
