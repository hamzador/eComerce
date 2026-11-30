package mobildev.iosm.com.ecom;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.adapter.ProductAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminProductsActivity extends AppCompatActivity implements ProductAdapter.Listener {
    private ProductAdapter adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products);

        RecyclerView recyclerView = findViewById(R.id.admin_products_list);
        emptyView = findViewById(R.id.empty_admin_products);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this);
        recyclerView.setAdapter(adapter);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        adapter.submit(ShopRepository.get().getProducts());
        emptyView.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        TextView banner = findViewById(R.id.low_stock_banner);
        int low = ShopRepository.get().getLowStock().size();
        if (low > 0) {
            banner.setVisibility(View.VISIBLE);
            banner.setText(getString(R.string.low_stock_banner, low));
        } else {
            banner.setVisibility(View.GONE);
        }
    }

    @Override
    public void onProductClick(final Products product) {
        new AlertDialog.Builder(this)
                .setTitle(product.getPname())
                .setItems(new CharSequence[]{getString(R.string.edit_product), getString(R.string.delete)},
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) {
                                    Intent intent = new Intent(AdminProductsActivity.this,
                                            AdminAddNewProductActivity.class);
                                    intent.putExtra("pid", product.getPid());
                                    intent.putExtra("category", product.getCategory());
                                    startActivity(intent);
                                } else {
                                    ShopRepository.get().deleteProduct(product.getPid());
                                    Toast.makeText(AdminProductsActivity.this,
                                            R.string.product_deleted, Toast.LENGTH_SHORT).show();
                                    refresh();
                                }
                            }
                        })
                .show();
    }
}
