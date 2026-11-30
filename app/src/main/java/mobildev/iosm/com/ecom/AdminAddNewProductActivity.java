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
    private ImageView inputProductImage;
    private EditText inputProductName, inputProductDescription, inputProductPrice;
    private ProgressDialog loadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_new_product);

        categoryName = getIntent().getStringExtra("category");
        if (TextUtils.isEmpty(categoryName)) {
            categoryName = "tshirts";
        }

        loadingBar = new ProgressDialog(this);
        Button addNewProductButton = findViewById(R.id.add_new_product);
        inputProductImage = findViewById(R.id.select_product_image);
        inputProductDescription = findViewById(R.id.product_descryption);
        inputProductPrice = findViewById(R.id.product_price);
        inputProductName = findViewById(R.id.product_name);
        imagePath = "drawable:" + drawableFor(categoryName);
        ImageBinder.bind(inputProductImage, imagePath);
        Toast.makeText(this, categoryName, Toast.LENGTH_SHORT).show();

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
            } else {
                Toast.makeText(this, "Unable to read image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void validateProductData() {
        String description = inputProductDescription.getText().toString();
        String price = inputProductPrice.getText().toString();
        String name = inputProductName.getText().toString();
        if (TextUtils.isEmpty(imagePath)) {
            Toast.makeText(this, "Product image is mandatory", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Please write the product description", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(price)) {
            Toast.makeText(this, "Please write the product price", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please write the product name", Toast.LENGTH_SHORT).show();
        } else {
            saveProduct(name, description, price);
        }
    }

    private void saveProduct(String name, String description, String price) {
        loadingBar.setTitle("Adding New product");
        loadingBar.setMessage("Please wait while we add the product.");
        loadingBar.setCanceledOnTouchOutside(false);
        loadingBar.show();

        Calendar calendar = Calendar.getInstance();
        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(calendar.getTime());
        String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(calendar.getTime());
        Products product = new Products(name.trim(), description.trim(), price.trim(),
                imagePath, categoryName, "p" + System.currentTimeMillis(), date, time);
        ShopRepository.Result<Products> result = ShopRepository.get().addProduct(product);
        loadingBar.dismiss();
        if (!result.success) {
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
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
