package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class OrdersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_orders);

        RecyclerView recyclerView = findViewById(R.id.orders_list);
        TextView emptyView = findViewById(R.id.empty_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Order> orders = ShopRepository.get().getOrdersForUser(PreValent.CurrentOnLineUser.getPhone());
        recyclerView.setAdapter(new OrderAdapter(orders, false, new OnOrdersChanged() {
            @Override
            public void onChanged() {
                recreate();
            }
        }));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    public interface OnOrdersChanged {
        void onChanged();
    }

    public static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {
        private final List<Order> orders;
        private final boolean adminMode;
        private final OnOrdersChanged listener;

        OrderAdapter(List<Order> orders, boolean adminMode, OnOrdersChanged listener) {
            this.orders = orders == null ? new ArrayList<Order>() : orders;
            this.adminMode = adminMode;
            this.listener = listener;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item_layout, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            final Order order = orders.get(position);
            holder.name.setText(order.getName());
            holder.phone.setText(order.getPhone());
            holder.total.setText(holder.itemView.getContext()
                    .getString(R.string.total_price) + " : " + order.getTotalAmount() + " DH");
            holder.address.setText(order.getAddress() + ", " + order.getCity());
            holder.date.setText(order.getDate() + " " + order.getTime());
            holder.state.setText(order.labelFr());
            holder.payment.setText(order.paymentLabelFr());
            int color = R.color.warning;
            if (Order.STATE_SHIPPED.equals(order.getState())) {
                color = R.color.colorPrimary;
            } else if (Order.STATE_DELIVERED.equals(order.getState())) {
                color = R.color.success;
            } else if (Order.STATE_CANCELLED.equals(order.getState())) {
                color = R.color.danger;
            }
            holder.state.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), color));

            boolean canCancel = !adminMode && order.canCancel();
            holder.cancelBtn.setVisibility(canCancel ? View.VISIBLE : View.GONE);
            holder.printBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(Intent.EXTRA_SUBJECT, "Commande " + order.getOid());
                    share.putExtra(Intent.EXTRA_TEXT, order.receiptText());
                    v.getContext().startActivity(Intent.createChooser(share, v.getContext().getString(R.string.print_receipt)));
                }
            });
            holder.cancelBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShopRepository.Result<Order> result = ShopRepository.get()
                            .cancelOrder(order.getOid(), order.getPhone());
                    if (!result.success) {
                        Toast.makeText(v.getContext(), result.message, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(v.getContext(), R.string.order_cancelled, Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onChanged();
                    } else {
                        order.setState(Order.STATE_CANCELLED);
                        notifyItemChanged(holder.getBindingAdapterPosition());
                    }
                }
            });

            if (!adminMode) {
                holder.shipBtn.setVisibility(View.GONE);
            } else if (Order.STATE_PENDING.equals(order.getState())) {
                holder.shipBtn.setVisibility(View.VISIBLE);
                holder.shipBtn.setText(R.string.ship);
            } else if (Order.STATE_SHIPPED.equals(order.getState())) {
                holder.shipBtn.setVisibility(View.VISIBLE);
                holder.shipBtn.setText(R.string.deliver);
            } else {
                holder.shipBtn.setVisibility(View.GONE);
            }

            holder.productsBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(v.getContext(), AdminUserProductsActivity.class);
                    intent.putExtra("oid", order.getOid());
                    v.getContext().startActivity(intent);
                }
            });
            holder.shipBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Order.STATE_PENDING.equals(order.getState())) {
                        ShopRepository.get().shipOrder(order.getOid());
                    } else {
                        ShopRepository.get().deliverOrder(order.getOid());
                    }
                    if (listener != null) {
                        listener.onChanged();
                    } else {
                        order.setState(ShopRepository.get().getOrder(order.getOid()).getState());
                        notifyItemChanged(holder.getBindingAdapterPosition());
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView name, phone, total, address, date, state, payment;
            final android.widget.Button shipBtn;
            final android.widget.Button cancelBtn;
            final android.widget.Button printBtn;
            final View productsBtn;

            Holder(View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.order_user_name);
                phone = itemView.findViewById(R.id.order_phone_number);
                total = itemView.findViewById(R.id.order_total_price);
                address = itemView.findViewById(R.id.order_address);
                date = itemView.findViewById(R.id.order_date_time);
                state = itemView.findViewById(R.id.order_state);
                payment = itemView.findViewById(R.id.order_payment);
                productsBtn = itemView.findViewById(R.id.show_products_btn);
                shipBtn = itemView.findViewById(R.id.ship_order_btn);
                cancelBtn = itemView.findViewById(R.id.cancel_order_btn);
                printBtn = itemView.findViewById(R.id.print_receipt_btn);
            }
        }
    }
}
