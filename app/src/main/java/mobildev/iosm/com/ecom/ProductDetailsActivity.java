package mobildev.iosm.com.ecom;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.Model.Review;
import mobildev.iosm.com.ecom.PreValent.PreValent;
import mobildev.iosm.com.ecom.adapter.ProductAdapter;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class ProductDetailsActivity extends AppCompatActivity implements ProductAdapter.Listener {
    private TextView quantityValue;
    private Products product;
    private int quantity = 1;
    private ChipGroup sizeGroup;
    private ChipGroup colorGroup;
    private MaterialButton favoriteBtn;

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
        ShopRepository.get().recordView(PreValent.CurrentOnLineUser.getPhone(), product.getPid());

        Button addToCartBtn = findViewById(R.id.pd_add_to_cart_button);
        Button minusBtn = findViewById(R.id.qty_minus);
        Button plusBtn = findViewById(R.id.qty_plus);
        quantityValue = findViewById(R.id.qty_value);
        ImageView productImage = findViewById(R.id.product_image_details);
        TextView productName = findViewById(R.id.product_name_details);
        TextView productDescription = findViewById(R.id.product_description_details);
        TextView productPrice = findViewById(R.id.product_price_details);
        TextView productStock = findViewById(R.id.product_stock_details);
        TextView productRating = findViewById(R.id.product_rating_details);
        sizeGroup = findViewById(R.id.size_group);
        colorGroup = findViewById(R.id.color_group);
        favoriteBtn = findViewById(R.id.favorite_btn);

        productName.setText(product.getPname());
        productDescription.setText(product.getDescription());
        productPrice.setText(getString(R.string.price_format, product.getPrice()));
        ImageBinder.bind(productImage, product.getImage());
        quantityValue.setText(String.valueOf(quantity));
        fillChips(sizeGroup, product.getSizes());
        fillChips(colorGroup, product.getColors());
        refreshFavorite();
        refreshRating(productRating);
        renderReviews();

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

        RecyclerView related = findViewById(R.id.related_list);
        related.setLayoutManager(new LinearLayoutManager(this));
        ProductAdapter relatedAdapter = new ProductAdapter(this);
        related.setAdapter(relatedAdapter);
        relatedAdapter.submit(ShopRepository.get().getRelated(product.getPid(), 4));

        Spinner ratingSpinner = findViewById(R.id.rating_spinner);
        ratingSpinner.setAdapter(ArrayAdapter.createFromResource(
                this, R.array.rating_values, android.R.layout.simple_spinner_dropdown_item));

        favoriteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ShopRepository.get().toggleFavorite(PreValent.CurrentOnLineUser.getPhone(), product.getPid());
                refreshFavorite();
            }
        });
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
                String size = selectedChip(sizeGroup);
                String color = selectedChip(colorGroup);
                if ((sizeGroup.getChildCount() > 0 && size.isEmpty())
                        || (colorGroup.getChildCount() > 0 && color.isEmpty())) {
                    Toast.makeText(ProductDetailsActivity.this, R.string.variant_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                Cart item = new Cart(product.getPid(), product.getPname(), product.getPrice(),
                        String.valueOf(quantity), "", size, color);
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
        findViewById(R.id.publish_review_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int rating = 5 - ratingSpinner.getSelectedItemPosition();
                if (rating < 1) {
                    rating = 5;
                }
                EditText comment = findViewById(R.id.review_comment);
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
                        .format(Calendar.getInstance().getTime());
                ShopRepository.Result<Review> result = ShopRepository.get().addReview(
                        PreValent.CurrentOnLineUser.getPhone(),
                        product.getPid(),
                        rating,
                        comment.getText() == null ? "" : comment.getText().toString(),
                        date
                );
                if (!result.success) {
                    Toast.makeText(ProductDetailsActivity.this, result.message, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(ProductDetailsActivity.this, R.string.review_saved, Toast.LENGTH_SHORT).show();
                refreshRating(productRating);
                renderReviews();
            }
        });
    }

    @Override
    public void onProductClick(Products related) {
        Intent intent = new Intent(this, ProductDetailsActivity.class);
        intent.putExtra("pid", related.getPid());
        startActivity(intent);
    }

    private void refreshFavorite() {
        boolean fav = ShopRepository.get().isFavorite(PreValent.CurrentOnLineUser.getPhone(), product.getPid());
        favoriteBtn.setText(fav ? R.string.remove_favorite : R.string.add_favorite);
    }

    private void refreshRating(TextView view) {
        float average = ShopRepository.get().averageRating(product.getPid());
        int count = ShopRepository.get().getReviews(product.getPid()).size();
        if (count == 0) {
            view.setText(R.string.no_reviews);
        } else {
            view.setText(String.format(Locale.FRANCE, "★ %.1f · %d avis", average, count));
        }
    }

    private void renderReviews() {
        LinearLayout container = findViewById(R.id.reviews_container);
        container.removeAllViews();
        List<Review> reviews = ShopRepository.get().getReviews(product.getPid());
        if (reviews.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_reviews);
            container.addView(empty);
            return;
        }
        for (Review review : reviews) {
            TextView line = new TextView(this);
            line.setPadding(0, 8, 0, 8);
            line.setText(review.getUsername() + " " + review.stars() + "\n" + review.getComment());
            container.addView(line);
        }
    }

    private void fillChips(ChipGroup group, List<String> values) {
        group.removeAllViews();
        if (values == null) {
            return;
        }
        for (int i = 0; i < values.size(); i++) {
            Chip chip = new Chip(this);
            chip.setText(values.get(i));
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            group.addView(chip);
        }
    }

    private String selectedChip(ChipGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            Chip chip = (Chip) group.getChildAt(i);
            if (chip.isChecked()) {
                return chip.getText().toString();
            }
        }
        return "";
    }
}
