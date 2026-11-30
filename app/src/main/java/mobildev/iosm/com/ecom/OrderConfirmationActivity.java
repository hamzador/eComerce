package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.Model.Order;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class OrderConfirmationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        String oid = getIntent().getStringExtra("oid");
        Order order = ShopRepository.get().getOrder(oid);
        TextView number = findViewById(R.id.confirmation_number);
        TextView details = findViewById(R.id.confirmation_details);
        if (order == null) {
            number.setText(oid);
            details.setText(R.string.empty_orders);
        } else {
            number.setText(getString(R.string.order_number, order.getOid()));
            details.setText(order.paymentLabelFr() + "\n"
                    + order.getName() + "\n"
                    + order.getAddress() + ", " + order.getCity() + "\n"
                    + getString(R.string.total_price) + " : " + order.getTotalAmount() + " DH\n"
                    + order.labelFr());
        }

        findViewById(R.id.print_receipt_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (order == null) {
                    return;
                }
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_SUBJECT, "Commande " + order.getOid());
                share.putExtra(Intent.EXTRA_TEXT, order.receiptText());
                startActivity(Intent.createChooser(share, getString(R.string.print_receipt)));
            }
        });
        findViewById(R.id.view_orders_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OrderConfirmationActivity.this, OrdersActivity.class));
                finish();
            }
        });
        findViewById(R.id.back_home_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OrderConfirmationActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }
}
