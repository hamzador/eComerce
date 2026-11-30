package mobildev.iosm.com.ecom;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminNewOrdersActivity extends AppCompatActivity implements OrdersActivity.OnOrdersChanged {
    private RecyclerView recyclerView;
    private TextView emptyView;
    private TextView revenueView;
    private Spinner filter;
    private String currentFilter = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        recyclerView = findViewById(R.id.orders_list);
        emptyView = findViewById(R.id.empty_orders);
        revenueView = findViewById(R.id.today_revenue);
        filter = findViewById(R.id.order_filter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        revenueView.setVisibility(View.VISIBLE);
        filter.setVisibility(View.VISIBLE);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.order_filters, android.R.layout.simple_spinner_dropdown_item);
        filter.setAdapter(adapter);
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1) {
                    currentFilter = Order.STATE_PENDING;
                } else if (position == 2) {
                    currentFilter = Order.STATE_SHIPPED;
                } else if (position == 3) {
                    currentFilter = Order.STATE_DELIVERED;
                } else {
                    currentFilter = null;
                }
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public void onChanged() {
        refresh();
    }

    private void refresh() {
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
                .format(Calendar.getInstance().getTime());
        revenueView.setText(getString(R.string.today_revenue, ShopRepository.get().revenueForDate(today)));
        List<Order> orders = ShopRepository.get().getOrders(currentFilter);
        recyclerView.setAdapter(new OrdersActivity.OrderAdapter(orders, true, this));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
