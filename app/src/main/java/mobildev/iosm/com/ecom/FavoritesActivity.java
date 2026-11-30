package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.adapter.ProductAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class FavoritesActivity extends AppCompatActivity implements ProductAdapter.Listener {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_favorites);
        RecyclerView list = findViewById(R.id.favorites_list);
        TextView empty = findViewById(R.id.empty_favorites);
        list.setLayoutManager(new LinearLayoutManager(this));
        ProductAdapter adapter = new ProductAdapter(this);
        list.setAdapter(adapter);
        List<Products> favorites = ShopRepository.get()
                .getFavoriteProducts(PreValent.CurrentOnLineUser.getPhone());
        adapter.submit(favorites);
        empty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onProductClick(Products product) {
        Intent intent = new Intent(this, ProductDetailsActivity.class);
        intent.putExtra("pid", product.getPid());
        startActivity(intent);
    }
}
