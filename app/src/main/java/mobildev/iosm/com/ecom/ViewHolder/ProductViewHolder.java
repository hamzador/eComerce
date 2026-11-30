package mobildev.iosm.com.ecom.ViewHolder;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import mobildev.iosm.com.ecom.R;
import mobildev.iosm.com.ecom.interfaces.ItemClickListner;

public class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
    public TextView txtProductName, txtProductDescreption, txtProductPrice, txtProductStock, txtProductBadge;
    public ImageView imageView;
    public ItemClickListner listner;

    public ProductViewHolder(View itemView) {
        super(itemView);
        imageView = itemView.findViewById(R.id.product_image);
        txtProductName = itemView.findViewById(R.id.product_name);
        txtProductDescreption = itemView.findViewById(R.id.product_description);
        txtProductPrice = itemView.findViewById(R.id.product_price);
        txtProductStock = itemView.findViewById(R.id.product_stock);
        txtProductBadge = itemView.findViewById(R.id.product_badge);
        itemView.setOnClickListener(this);
    }

    public void setItemClickListner(ItemClickListner listner) {
        this.listner = listner;
    }

    @Override
    public void onClick(View v) {
        if (listner != null) {
            listner.onClick(v, getBindingAdapterPosition(), false);
        }
    }
}
