package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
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
        findViewById(R.id.admin_period).setVisibility(View.VISIBLE);
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1) {
                    currentFilter = Order.STATE_PENDING;
                } else if (position == 2) {
                    currentFilter = Order.STATE_SHIPPED;
                } else if (position == 3) {
                    currentFilter = Order.STATE_DELIVERED;
                } else if (position == 4) {
                    currentFilter = Order.STATE_CANCELLED;
                } else {
                    currentFilter = null;
                }
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        ((EditText) findViewById(R.id.from_date)).addTextChangedListener(watcher);
        ((EditText) findViewById(R.id.to_date)).addTextChangedListener(watcher);
        findViewById(R.id.export_csv_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/csv");
                share.putExtra(Intent.EXTRA_SUBJECT, "commandes.csv");
                share.putExtra(Intent.EXTRA_TEXT, ShopRepository.get().exportOrdersCsv());
                startActivity(Intent.createChooser(share, getString(R.string.export_csv)));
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
        String from = text(R.id.from_date);
        String to = text(R.id.to_date);
        if (from.length() > 0 && to.length() > 0) {
            revenueView.setText(getString(R.string.period_revenue,
                    ShopRepository.get().revenueBetween(from, to)));
        } else {
            revenueView.setText(getString(R.string.today_revenue, ShopRepository.get().revenueForDate(today)));
        }
        List<Order> orders = ShopRepository.get().getOrders(currentFilter);
        recyclerView.setAdapter(new OrdersActivity.OrderAdapter(orders, true, this));
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String text(int id) {
        EditText field = findViewById(id);
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
