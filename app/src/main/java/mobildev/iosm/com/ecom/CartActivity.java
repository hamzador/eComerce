package mobildev.iosm.com.ecom;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.adapter.CartAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {
    private CartAdapter adapter;
    private TextView txtTotalAmount;
    private TextView emptyView;
    private Button nextProcessBtn;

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

        nextProcessBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ShopRepository.get().getCart(PreValent.CurrentOnLineUser.getPhone()).isEmpty()) {
                    Toast.makeText(CartActivity.this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(CartActivity.this, ConfirmFinalOrderActivity.class);
                intent.putExtra("TotalPrice", String.valueOf(
                        ShopRepository.get().cartTotal(PreValent.CurrentOnLineUser.getPhone())));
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
        int total = ShopRepository.get().cartTotal(phone);
        txtTotalAmount.setText("Total: " + total + " DH");
        boolean empty = adapter.getItemCount() == 0;
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        nextProcessBtn.setEnabled(!empty);
    }

    @Override
    public void onCartClick(final Cart item) {
        final String[] options = new String[]{"Increase quantity", "Decrease quantity", "Remove"};
        new AlertDialog.Builder(this)
                .setTitle(item.getPname())
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int current = ShopRepository.parseQuantity(item.getQuantity());
                        if (which == 0) {
                            ShopRepository.get().updateCartQuantity(
                                    PreValent.CurrentOnLineUser.getPhone(), item.getPid(), current + 1);
                        } else if (which == 1) {
                            ShopRepository.get().updateCartQuantity(
                                    PreValent.CurrentOnLineUser.getPhone(), item.getPid(), current - 1);
                        } else {
                            ShopRepository.get().removeFromCart(
                                    PreValent.CurrentOnLineUser.getPhone(), item.getPid());
                        }
                        refresh();
                    }
                })
                .show();
    }
}
