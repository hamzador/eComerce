package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class ProductDetailsActivity extends AppCompatActivity {
    private TextView quantityValue;
    private TextView productPrice;
    private TextView productDescription;
    private TextView productName;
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
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Button addToCartBtn = findViewById(R.id.pd_add_to_cart_button);
        Button minusBtn = findViewById(R.id.qty_minus);
        Button plusBtn = findViewById(R.id.qty_plus);
        quantityValue = findViewById(R.id.qty_value);
        ImageView productImage = findViewById(R.id.product_image_details);
        productName = findViewById(R.id.product_name_details);
        productDescription = findViewById(R.id.product_description_details);
        productPrice = findViewById(R.id.product_price_details);

        productName.setText(product.getPname());
        productDescription.setText(product.getDescription());
        productPrice.setText(product.getPrice() + " DH");
        ImageBinder.bind(productImage, product.getImage());
        quantityValue.setText(String.valueOf(quantity));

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
                if (quantity < 20) {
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
                ShopRepository.get().addToCart(PreValent.CurrentOnLineUser.getPhone(), item);
                Toast.makeText(ProductDetailsActivity.this, "Added to cart", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(ProductDetailsActivity.this, CartActivity.class));
            }
        });
    }
}
