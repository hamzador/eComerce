package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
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
        recyclerView.setAdapter(new OrderAdapter(orders, false));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    public static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {
        private final List<Order> orders;
        private final boolean adminMode;

        OrderAdapter(List<Order> orders, boolean adminMode) {
            this.orders = orders == null ? new ArrayList<Order>() : orders;
            this.adminMode = adminMode;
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
            holder.total.setText("Total: " + order.getTotalAmount() + " DH");
            holder.address.setText(order.getAddress() + ", " + order.getCity());
            holder.date.setText(order.getDate() + " " + order.getTime());
            holder.state.setText(order.getState());
            holder.shipBtn.setVisibility(adminMode && Order.STATE_NOT_SHIPPED.equals(order.getState())
                    ? View.VISIBLE : View.GONE);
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
                    ShopRepository.get().shipOrder(order.getOid());
                    order.setState(Order.STATE_SHIPPED);
                    notifyItemChanged(holder.getBindingAdapterPosition());
                }
            });
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView name, phone, total, address, date, state;
            final View productsBtn, shipBtn;

            Holder(View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.order_user_name);
                phone = itemView.findViewById(R.id.order_phone_number);
                total = itemView.findViewById(R.id.order_total_price);
                address = itemView.findViewById(R.id.order_address);
                date = itemView.findViewById(R.id.order_date_time);
                state = itemView.findViewById(R.id.order_state);
                productsBtn = itemView.findViewById(R.id.show_products_btn);
                shipBtn = itemView.findViewById(R.id.ship_order_btn);
            }
        }
    }
}
