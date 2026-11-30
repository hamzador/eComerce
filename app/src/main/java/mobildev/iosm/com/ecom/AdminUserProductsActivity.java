package mobildev.iosm.com.ecom;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.adapter.CartAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminUserProductsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_products);

        String oid = getIntent().getStringExtra("oid");
        Order order = ShopRepository.get().getOrder(oid);
        RecyclerView recyclerView = findViewById(R.id.products_list);
        TextView emptyView = findViewById(R.id.empty_products);
        TextView header = findViewById(R.id.order_products_header);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        CartAdapter adapter = new CartAdapter(null, true);
        recyclerView.setAdapter(adapter);
        if (order == null) {
            header.setText("Order not found");
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        header.setText(order.getName() + " • " + order.getTotalAmount() + " DH");
        adapter.submit(order.getProducts());
        emptyView.setVisibility(order.getProducts() == null || order.getProducts().isEmpty()
                ? View.VISIBLE : View.GONE);
    }
}
