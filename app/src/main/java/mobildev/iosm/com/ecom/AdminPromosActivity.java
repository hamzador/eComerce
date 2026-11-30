package mobildev.iosm.com.ecom;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import mobildev.iosm.com.ecom.Model.Promo;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminPromosActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_promos);

        final Spinner type = findViewById(R.id.promo_type);
        type.setAdapter(ArrayAdapter.createFromResource(
                this, R.array.promo_types, android.R.layout.simple_spinner_dropdown_item));
        refresh();
        findViewById(R.id.save_promo_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText code = findViewById(R.id.promo_code);
                EditText value = findViewById(R.id.promo_value);
                Promo promo = new Promo();
                promo.setCode(code.getText() == null ? "" : code.getText().toString());
                int selected = type.getSelectedItemPosition();
                if (selected == 1) {
                    promo.setType(Promo.TYPE_AMOUNT);
                } else if (selected == 2) {
                    promo.setType(Promo.TYPE_SHIPPING);
                } else {
                    promo.setType(Promo.TYPE_PERCENT);
                }
                try {
                    promo.setValue(Integer.parseInt(value.getText() == null ? "0" : value.getText().toString()));
                } catch (NumberFormatException e) {
                    promo.setValue(0);
                }
                ShopRepository.Result<Promo> result = ShopRepository.get().savePromo(promo);
                if (!result.success) {
                    Toast.makeText(AdminPromosActivity.this, result.message, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(AdminPromosActivity.this, R.string.product_saved, Toast.LENGTH_SHORT).show();
                refresh();
            }
        });
    }

    private void refresh() {
        LinearLayout container = findViewById(R.id.promos_container);
        container.removeAllViews();
        List<Promo> promos = ShopRepository.get().getPromos();
        for (final Promo promo : promos) {
            TextView line = new TextView(this);
            line.setPadding(0, 12, 0, 4);
            line.setText(promo.getCode() + " · " + promo.describe()
                    + (promo.isActive() ? "" : " (inactif)"));
            container.addView(line);
            com.google.android.material.button.MaterialButton delete =
                    new com.google.android.material.button.MaterialButton(this, null,
                            com.google.android.material.R.attr.materialButtonOutlinedStyle);
            delete.setText(R.string.delete_promo);
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShopRepository.get().deletePromo(promo.getCode());
                    refresh();
                }
            });
            container.addView(delete);
        }
    }
}
