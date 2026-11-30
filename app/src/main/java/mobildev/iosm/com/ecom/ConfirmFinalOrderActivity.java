package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class ConfirmFinalOrderActivity extends AppCompatActivity {
    private EditText nameEdit, phoneEdit, addressEdit, cityEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_confirm_final_order);

        nameEdit = findViewById(R.id.shipment_name);
        phoneEdit = findViewById(R.id.shipment_phone);
        addressEdit = findViewById(R.id.shipment_address);
        cityEdit = findViewById(R.id.shipment_city);
        Button confirmBtn = findViewById(R.id.confirm_order_btn);

        String total = getIntent().getStringExtra("TotalPrice");
        confirmBtn.setText("Confirm order • " + total + " DH");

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
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(calendar.getTime());
                String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(calendar.getTime());
                ShopRepository.Result<Order> result = ShopRepository.get().placeOrder(
                        PreValent.CurrentOnLineUser.getPhone(),
                        nameEdit.getText().toString(),
                        addressEdit.getText().toString(),
                        cityEdit.getText().toString(),
                        date,
                        time
                );
                if (!result.success) {
                    Toast.makeText(ConfirmFinalOrderActivity.this, result.message, Toast.LENGTH_LONG).show();
                    return;
                }
                ShopRepository.get().updateProfile(
                        PreValent.CurrentOnLineUser.getPhone(),
                        nameEdit.getText().toString(),
                        addressEdit.getText().toString(),
                        PreValent.CurrentOnLineUser.getImage()
                );
                PreValent.CurrentOnLineUser.setUsername(nameEdit.getText().toString().trim());
                PreValent.CurrentOnLineUser.setAddress(addressEdit.getText().toString().trim());
                Toast.makeText(ConfirmFinalOrderActivity.this, "Order placed successfully", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(ConfirmFinalOrderActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
