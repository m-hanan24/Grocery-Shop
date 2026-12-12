package com.example.groceryshop.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.groceryshop.models.Order;
import com.example.groceryshop.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private final Context context;
    private final List<Order> orders = new ArrayList<>();
    private final OnOrderClickListener listener;

    public OrderAdapter(Context context, List<Order> initialOrders, OnOrderClickListener listener) {
        this.context = context;
        this.listener = listener;
        if (initialOrders != null) {
            this.orders.addAll(initialOrders);
        }
    }

    public void updateOrders(List<Order> newOrders) {
        orders.clear();
        if (newOrders != null) {
            orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvOrderNumber;
        private final TextView tvOrderStatus;
        private final TextView tvOrderDate;
        private final TextView tvOrderItems;
        private final TextView tvOrderTotal;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderNumber = itemView.findViewById(R.id.tv_order_number);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvOrderItems = itemView.findViewById(R.id.tv_order_items_summary);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
        }

        void bind(Order order) {
            tvOrderNumber.setText(context.getString(R.string.order_number, order.getOrderId()));
            tvOrderStatus.setText(order.getStatus());
            tvOrderDate.setText(order.getOrderDate());
            tvOrderItems.setText(context.getString(R.string.order_items_label, order.getItemsSummary()));
            tvOrderTotal.setText(ValidationUtils.formatCurrency(order.getTotalAmount()));
            itemView.setOnClickListener(v -> listener.onOrderClick(order));
        }
    }
}
