package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.SessionPrefs;

public class AdminCategoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_category);

        bind(R.id.tshorts, "tshirts");
        bind(R.id.sports_tshorts, "sports");
        bind(R.id.female_dresses, "femaleDresses");
        bind(R.id.sweather, "sweather");
        bind(R.id.glasses, "glasses");
        bind(R.id.purses_bags_wallets, "purses_bags");
        bind(R.id.hats_caps, "hats");
        bind(R.id.shoess, "shoess");
        bind(R.id.headphoness_handFree, "headphoness");
        bind(R.id.laptops_pc, "laptops");
        bind(R.id.watches, "watches");
        bind(R.id.mobiles, "mobiles");

        findViewById(R.id.admin_new_orders_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminCategoryActivity.this, AdminNewOrdersActivity.class));
            }
        });
        findViewById(R.id.admin_promos_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminCategoryActivity.this, AdminPromosActivity.class));
            }
        });
        findViewById(R.id.admin_maintain_products_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminCategoryActivity.this, AdminProductsActivity.class));
            }
        });
        findViewById(R.id.admin_logout_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new SessionPrefs(AdminCategoryActivity.this).clear();
                PreValent.CurrentOnLineUser = null;
                PreValent.IsAdmin = false;
                Intent intent = new Intent(AdminCategoryActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void bind(int viewId, final String category) {
        findViewById(viewId).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminCategoryActivity.this, AdminAddNewProductActivity.class);
                intent.putExtra("category", category);
                startActivity(intent);
            }
        });
    }
}
