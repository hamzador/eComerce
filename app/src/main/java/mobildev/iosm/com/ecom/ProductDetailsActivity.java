package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class ProductDetailsActivity extends AppCompatActivity {
    private TextView quantityValue;
    private Products product;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PreValent.requireUser(this)) {
            return;
        }
        setContentView(R.layout.activity_product_details);

        String productId = getIntent().getStringExtra("pid");
        product = ShopRepository.get().getProduct(productId);
        if (product == null) {
            Toast.makeText(this, R.string.empty_products, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Button addToCartBtn = findViewById(R.id.pd_add_to_cart_button);
        Button minusBtn = findViewById(R.id.qty_minus);
        Button plusBtn = findViewById(R.id.qty_plus);
        quantityValue = findViewById(R.id.qty_value);
        ImageView productImage = findViewById(R.id.product_image_details);
        TextView productName = findViewById(R.id.product_name_details);
        TextView productDescription = findViewById(R.id.product_description_details);
        TextView productPrice = findViewById(R.id.product_price_details);
        TextView productStock = findViewById(R.id.product_stock_details);

        productName.setText(product.getPname());
        productDescription.setText(product.getDescription());
        productPrice.setText(getString(R.string.price_format, product.getPrice()));
        ImageBinder.bind(productImage, product.getImage());
        quantityValue.setText(String.valueOf(quantity));
        if (product.isInStock()) {
            productStock.setText(getString(R.string.stock_label, product.getStock()));
            productStock.setTextColor(ContextCompat.getColor(this, R.color.success));
            addToCartBtn.setEnabled(true);
        } else {
            productStock.setText(R.string.out_of_stock);
            productStock.setTextColor(ContextCompat.getColor(this, R.color.danger));
            addToCartBtn.setEnabled(false);
            addToCartBtn.setText(R.string.out_of_stock);
        }

        minusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (quantity > 1) {
                    quantity--;
                    quantityValue.setText(String.valueOf(quantity));
                }
            }
        });
        plusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (quantity < product.getStock()) {
                    quantity++;
                    quantityValue.setText(String.valueOf(quantity));
                }
            }
        });
        addToCartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Cart item = new Cart(product.getPid(), product.getPname(), product.getPrice(),
                        String.valueOf(quantity), "");
                ShopRepository.Result<Void> result = ShopRepository.get()
                        .addToCart(PreValent.CurrentOnLineUser.getPhone(), item);
                if (!result.success) {
                    Toast.makeText(ProductDetailsActivity.this, result.message, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(ProductDetailsActivity.this, R.string.added_to_cart, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(ProductDetailsActivity.this, CartActivity.class));
            }
        });
    }
}
