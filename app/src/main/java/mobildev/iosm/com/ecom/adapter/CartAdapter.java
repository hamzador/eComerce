package mobildev.iosm.com.ecom.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import mobildev.iosm.com.ecom.Model.Cart;
import mobildev.iosm.com.ecom.R;
import mobildev.iosm.com.ecom.ViewHolder.CartViewHolder;
import mobildev.iosm.com.ecom.data.ShopRepository;

public class CartAdapter extends RecyclerView.Adapter<CartViewHolder> {
    public interface Listener {
        void onCartClick(Cart item);
    }

    private final List<Cart> items = new ArrayList<Cart>();
    private final Listener listener;
    private final boolean showLineTotal;

    public CartAdapter(Listener listener, boolean showLineTotal) {
        this.listener = listener;
        this.showLineTotal = showLineTotal;
    }

    public void submit(List<Cart> cartItems) {
        items.clear();
        if (cartItems != null) {
            items.addAll(cartItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cart_items_layout, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        final Cart item = items.get(position);
        String name = item.getPname();
        if (item.variantLabel().length() > 0) {
            name = name + " · " + item.variantLabel();
        }
        holder.txtProductName.setText(name);
        holder.txtProductQuantity.setText(holder.itemView.getContext()
                .getString(R.string.qty_label, item.getQuantity()));
        if (showLineTotal) {
            holder.txtProductPrice.setText(ShopRepository.lineTotal(item) + " DH");
        } else {
            holder.txtProductPrice.setText(holder.itemView.getContext()
                    .getString(R.string.price_format, item.getPrice()));
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onCartClick(item);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
