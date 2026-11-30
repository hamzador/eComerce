package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.adapter.ProductAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class SearchProductsActivity extends AppCompatActivity implements ProductAdapter.Listener {
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_TITLE = "title";

    private ProductAdapter adapter;
    private TextView emptyView;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_search_products);

        category = getIntent().getStringExtra(EXTRA_CATEGORY);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title == null ? getString(R.string.action_search) : title);
        }

        EditText searchInput = findViewById(R.id.search_product_name);
        emptyView = findViewById(R.id.empty_search);
        RecyclerView recyclerView = findViewById(R.id.search_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this);
        recyclerView.setAdapter(adapter);

        if (category != null) {
            searchInput.setHint("Search in " + category);
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        CatalogFilters.bind(this, new Runnable() {
            @Override
            public void run() {
                refresh(searchInput.getText() == null ? "" : searchInput.getText().toString());
            }
        });
        refresh("");
    }

    private void refresh(String query) {
        List<Products> products = ShopRepository.get()
                .getProducts(CatalogFilters.read(this, category, query));
        adapter.submit(products);
        emptyView.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onProductClick(Products product) {
        Intent intent = new Intent(this, ProductDetailsActivity.class);
        intent.putExtra("pid", product.getPid());
        startActivity(intent);
    }
}
