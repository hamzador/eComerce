package mobildev.iosm.com.ecom;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminNewOrdersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        RecyclerView recyclerView = findViewById(R.id.orders_list);
        TextView emptyView = findViewById(R.id.empty_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Order> orders = ShopRepository.get().getAllOrders();
        recyclerView.setAdapter(new OrdersActivity.OrderAdapter(orders, true));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("New orders");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        RecyclerView recyclerView = findViewById(R.id.orders_list);
        TextView emptyView = findViewById(R.id.empty_orders);
        List<Order> orders = ShopRepository.get().getAllOrders();
        recyclerView.setAdapter(new OrdersActivity.OrderAdapter(orders, true));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
