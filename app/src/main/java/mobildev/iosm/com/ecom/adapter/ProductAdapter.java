package mobildev.iosm.com.ecom.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import mobildev.iosm.com.ecom.ImageBinder;
import mobildev.iosm.com.ecom.Model.Products;
import mobildev.iosm.com.ecom.R;
import mobildev.iosm.com.ecom.ViewHolder.ProductViewHolder;

public class ProductAdapter extends RecyclerView.Adapter<ProductViewHolder> {
    public interface Listener {
        void onProductClick(Products product);
    }

    private final List<Products> items = new ArrayList<Products>();
    private final Listener listener;

    public ProductAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Products> products) {
        items.clear();
        if (products != null) {
            items.addAll(products);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_items_layout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        final Products product = items.get(position);
        holder.txtProductName.setText(product.getPname());
        holder.txtProductDescreption.setText(product.getDescription());
        holder.txtProductPrice.setText("Price = " + product.getPrice() + " DH");
        ImageBinder.bind(holder.imageView, product.getImage());
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
