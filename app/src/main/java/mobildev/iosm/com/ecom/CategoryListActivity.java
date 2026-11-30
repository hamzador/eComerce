package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.PreValent.PreValent;

public class CategoryListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_category_list);

        bind(R.id.tshorts, "tshirts", "Tee-shirts");
        bind(R.id.sports_tshorts, "sports", "Sport");
        bind(R.id.female_dresses, "femaleDresses", "Robes");
        bind(R.id.sweather, "sweather", "Pulls");
        bind(R.id.glasses, "glasses", "Lunettes");
        bind(R.id.purses_bags_wallets, "purses_bags", "Sacs");
        bind(R.id.hats_caps, "hats", "Chapeaux");
        bind(R.id.shoess, "shoess", "Chaussures");
        bind(R.id.headphoness_handFree, "headphoness", "Casques");
        bind(R.id.laptops_pc, "laptops", "Ordinateurs");
        bind(R.id.watches, "watches", "Montres");
        bind(R.id.mobiles, "mobiles", "Téléphones");
    }

    private void bind(int viewId, final String category, final String title) {
        findViewById(viewId).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CategoryListActivity.this, SearchProductsActivity.class);
                intent.putExtra(SearchProductsActivity.EXTRA_CATEGORY, category);
                intent.putExtra(SearchProductsActivity.EXTRA_TITLE, title);
                startActivity(intent);
            }
        });
    }
}
