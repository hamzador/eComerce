package mobildev.iosm.com.ecom;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class AdminAddNewProductActivity extends AppCompatActivity {
    private static final int GALLERY_PICK = 1;
    private String categoryName;
    private String imagePath;
    private String editingPid;
    private ImageView inputProductImage;
    private EditText inputProductName, inputProductDescription, inputProductPrice, inputProductStock;
    private ProgressDialog loadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_new_product);

        categoryName = getIntent().getStringExtra("category");
        editingPid = getIntent().getStringExtra("pid");
        if (TextUtils.isEmpty(categoryName)) {
            categoryName = "tshirts";
        }

        loadingBar = new ProgressDialog(this);
        Button addNewProductButton = findViewById(R.id.add_new_product);
        inputProductImage = findViewById(R.id.select_product_image);
        inputProductDescription = findViewById(R.id.product_descryption);
        inputProductPrice = findViewById(R.id.product_price);
        inputProductName = findViewById(R.id.product_name);
        inputProductStock = findViewById(R.id.product_stock);
        imagePath = "drawable:" + drawableFor(categoryName);

        if (!TextUtils.isEmpty(editingPid)) {
            Products existing = ShopRepository.get().getProduct(editingPid);
            if (existing != null) {
                categoryName = existing.getCategory();
                imagePath = existing.getImage();
                inputProductName.setText(existing.getPname());
                inputProductDescription.setText(existing.getDescription());
                inputProductPrice.setText(existing.getPrice());
                inputProductStock.setText(String.valueOf(existing.getStock()));
                addNewProductButton.setText(R.string.save);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(R.string.edit_product);
                }
            }
        } else {
            inputProductStock.setText("20");
        }
        ImageBinder.bind(inputProductImage, imagePath);

        inputProductImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent galleryIntent = new Intent(Intent.ACTION_GET_CONTENT);
                galleryIntent.setType("image/*");
                startActivityForResult(galleryIntent, GALLERY_PICK);
            }
        });
        addNewProductButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateProductData();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GALLERY_PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String copied = ImageBinder.copyToInternal(this, uri, "products");
            if (copied != null) {
                imagePath = copied;
                inputProductImage.setImageURI(uri);
            }
        }
    }

    private void validateProductData() {
        String description = inputProductDescription.getText().toString();
        String price = inputProductPrice.getText().toString();
        String name = inputProductName.getText().toString();
        if (TextUtils.isEmpty(imagePath) || TextUtils.isEmpty(description)
                || TextUtils.isEmpty(price) || TextUtils.isEmpty(name)) {
            Toast.makeText(this, R.string.empty_products, Toast.LENGTH_SHORT).show();
            return;
        }
        saveProduct(name, description, price);
    }

    private void saveProduct(String name, String description, String price) {
        loadingBar.setTitle(R.string.save);
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        Calendar calendar = Calendar.getInstance();
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(calendar.getTime());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.FRANCE).format(calendar.getTime());
        int stock = ShopRepository.parseQuantity(inputProductStock.getText().toString());
        String pid = TextUtils.isEmpty(editingPid) ? "p" + System.currentTimeMillis() : editingPid;
        Products product = new Products(name.trim(), description.trim(), price.trim(),
                imagePath, categoryName, pid, date, time, stock);
        ShopRepository.Result<Products> result = TextUtils.isEmpty(editingPid)
                ? ShopRepository.get().addProduct(product)
                : ShopRepository.get().updateProduct(product);
        loadingBar.dismiss();
        if (!result.success) {
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.product_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private String drawableFor(String category) {
        if ("femaleDresses".equals(category)) {
            return "female_dresses";
        }
        if ("purses_bags".equals(category)) {
            return "purses_bags";
        }
        if ("headphoness".equals(category)) {
            return "headphoness";
        }
        if ("shoess".equals(category)) {
            return "shoess";
        }
        if ("sweather".equals(category)) {
            return "sweather";
        }
        return category;
    }
}
