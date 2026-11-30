package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopPricing;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class ConfirmFinalOrderActivity extends AppCompatActivity {
    private TextInputEditText nameEdit, phoneEdit, addressEdit, cityEdit;
    private String promoCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_confirm_final_order);

        promoCode = getIntent().getStringExtra("promo");
        nameEdit = findViewById(R.id.shipment_name);
        phoneEdit = findViewById(R.id.shipment_phone);
        addressEdit = findViewById(R.id.shipment_address);
        cityEdit = findViewById(R.id.shipment_city);
        TextView recap = findViewById(R.id.order_recap);
        MaterialButton confirmBtn = findViewById(R.id.confirm_order_btn);

        ShopPricing.Quote quote = ShopRepository.get()
                .quoteCart(PreValent.CurrentOnLineUser.getPhone(), promoCode);
        recap.setText(getString(R.string.payment_cod) + "\n"
                + getString(R.string.subtotal) + " " + quote.subtotal + " DH\n"
                + getString(R.string.discount) + " −" + quote.discount + " DH\n"
                + getString(R.string.shipping) + " " + (quote.shipping == 0
                ? getString(R.string.free_shipping) : quote.shipping + " DH") + "\n"
                + getString(R.string.vat) + " " + quote.vat + " DH\n"
                + getString(R.string.total_price) + " " + quote.total + " DH");
        confirmBtn.setText(getString(R.string.confirm_order) + " • " + quote.total + " DH");

        nameEdit.setText(PreValent.CurrentOnLineUser.getUsername());
        phoneEdit.setText(PreValent.CurrentOnLineUser.getPhone());
        String savedAddress = PreValent.CurrentOnLineUser.getAddress();
        if (savedAddress != null && savedAddress.contains(",")) {
            int comma = savedAddress.lastIndexOf(',');
            addressEdit.setText(savedAddress.substring(0, comma).trim());
            cityEdit.setText(savedAddress.substring(comma + 1).trim());
        } else {
            addressEdit.setText(savedAddress);
        }

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(calendar.getTime());
                String time = new SimpleDateFormat("HH:mm:ss", Locale.FRANCE).format(calendar.getTime());
                ShopRepository.Result<Order> result = ShopRepository.get().placeOrder(
                        PreValent.CurrentOnLineUser.getPhone(),
                        text(nameEdit),
                        text(addressEdit),
                        text(cityEdit),
                        date,
                        time,
                        promoCode,
                        ShopPricing.PAYMENT_COD
                );
                if (!result.success) {
                    Toast.makeText(ConfirmFinalOrderActivity.this, result.message, Toast.LENGTH_LONG).show();
                    return;
                }
                ShopRepository.get().updateProfile(
                        PreValent.CurrentOnLineUser.getPhone(),
                        text(nameEdit),
                        text(addressEdit) + ", " + text(cityEdit),
                        PreValent.CurrentOnLineUser.getImage()
                );
                PreValent.CurrentOnLineUser.setUsername(text(nameEdit));
                PreValent.CurrentOnLineUser.setAddress(text(addressEdit) + ", " + text(cityEdit));
                Intent intent = new Intent(ConfirmFinalOrderActivity.this, OrderConfirmationActivity.class);
                intent.putExtra("oid", result.data.getOid());
                startActivity(intent);
                finish();
            }
        });
    }

    private String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
