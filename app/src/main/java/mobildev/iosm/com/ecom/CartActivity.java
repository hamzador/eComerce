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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.adapter.CartAdapter;
import mobildev.iosm.com.ecom.data.ShopPricing;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {
    private CartAdapter adapter;
    private TextView txtTotalAmount;
    private TextView emptyView;
    private TextView subtotalView;
    private TextView discountView;
    private TextView shippingView;
    private TextView vatView;
    private TextView promoMessage;
    private TextInputEditText promoInput;
    private MaterialButton nextProcessBtn;
    private View summary;
    private String promoCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_cart);

        RecyclerView recyclerView = findViewById(R.id.cart_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, true);
        recyclerView.setAdapter(adapter);

        nextProcessBtn = findViewById(R.id.next_process_btn);
        txtTotalAmount = findViewById(R.id.total_price);
        emptyView = findViewById(R.id.empty_cart);
        summary = findViewById(R.id.cart_summary);
        subtotalView = findViewById(R.id.subtotal_price);
        discountView = findViewById(R.id.discount_price);
        shippingView = findViewById(R.id.shipping_price);
        vatView = findViewById(R.id.vat_price);
        promoMessage = findViewById(R.id.promo_message);
        promoInput = findViewById(R.id.promo_input);

        findViewById(R.id.apply_promo_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promoCode = promoInput.getText() == null ? "" : promoInput.getText().toString();
                refresh();
            }
        });
        nextProcessBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ShopRepository.get().getCart(PreValent.CurrentOnLineUser.getPhone()).isEmpty()) {
                    Toast.makeText(CartActivity.this, R.string.empty_cart, Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(CartActivity.this, ConfirmFinalOrderActivity.class);
                intent.putExtra("promo", promoCode);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String phone = PreValent.CurrentOnLineUser.getPhone();
        adapter.submit(ShopRepository.get().getCart(phone));
        ShopPricing.Quote quote = ShopRepository.get().quoteCart(phone, promoCode);
        subtotalView.setText(getString(R.string.subtotal) + " : " + quote.subtotal + " DH");
        discountView.setText(getString(R.string.discount) + " : −" + quote.discount + " DH");
        shippingView.setText(getString(R.string.shipping) + " : "
                + (quote.shipping == 0 ? getString(R.string.free_shipping) : quote.shipping + " DH"));
        vatView.setText(getString(R.string.vat) + " : " + quote.vat + " DH");
        txtTotalAmount.setText(getString(R.string.total_price) + " : " + quote.total + " DH");
        if (quote.promoMessage != null && !quote.promoMessage.isEmpty()) {
            promoMessage.setText(quote.promoMessage);
        } else {
            promoMessage.setText(R.string.promo_hint);
        }
        boolean empty = adapter.getItemCount() == 0;
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        summary.setVisibility(empty ? View.GONE : View.VISIBLE);
        nextProcessBtn.setEnabled(!empty && quote.promoValid);
    }

    @Override
    public void onCartClick(final Cart item) {
        final String[] options = new String[]{
                getString(R.string.increase),
                getString(R.string.decrease),
                getString(R.string.remove)
        };
        new AlertDialog.Builder(this)
                .setTitle(item.getPname())
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int current = ShopRepository.parseQuantity(item.getQuantity());
                        if (which == 0) {
                            ShopRepository.Result<Void> result = ShopRepository.get().updateCartQuantity(
                                    PreValent.CurrentOnLineUser.getPhone(), item.lineKey(), current + 1);
                            if (!result.success) {
                                Toast.makeText(CartActivity.this, result.message, Toast.LENGTH_SHORT).show();
                            }
                        } else if (which == 1) {
                            ShopRepository.get().updateCartQuantity(
                                    PreValent.CurrentOnLineUser.getPhone(), item.lineKey(), current - 1);
                        } else {
                            ShopRepository.get().removeFromCart(
                                    PreValent.CurrentOnLineUser.getPhone(), item.lineKey());
                        }
                        refresh();
                    }
                })
                .show();
    }
}
