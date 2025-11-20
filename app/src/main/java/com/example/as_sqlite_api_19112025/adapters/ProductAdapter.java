package com.example.as_sqlite_api_19112025.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.as_sqlite_api_19112025.R;
import com.example.as_sqlite_api_19112025.database.DatabaseHelper;
import com.example.as_sqlite_api_19112025.models.Product;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;
    private OnItemClickListener listener;
    private DatabaseHelper dbHelper;
    private static final int DEFAULT_USER_ID = 1; // Usuario por defecto

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    public ProductAdapter(Context context, List<Product> productList, OnItemClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.title.setText(product.getTitle());
        holder.price.setText("$" + product.getPrice());

        if (product.getImages() != null && !product.getImages().isEmpty()) {
            String imageUrl = product.getImages().get(0);
            // Clean up URL if needed (sometimes API returns brackets/quotes in string)
             if (imageUrl.startsWith("[\"")) {
                imageUrl = imageUrl.replace("[\"", "").replace("\"]", "");
            }
            Picasso.get().load(imageUrl).placeholder(android.R.drawable.ic_menu_gallery).into(holder.image);
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Actualizar estado del botón de favorito
        boolean isFavorite = dbHelper.isFavorite(product.getId(), DEFAULT_USER_ID);
        holder.iconFavorite.setText(isFavorite ? "❤️" : "🤍");

        // Click en el item completo
        holder.itemView.setOnClickListener(v -> listener.onItemClick(product));
        
        // Click en el botón de favorito
        holder.favoriteCard.setOnClickListener(v -> {
            boolean currentFavorite = dbHelper.isFavorite(product.getId(), DEFAULT_USER_ID);
            
            if (currentFavorite) {
                dbHelper.removeFavorite(product.getId(), DEFAULT_USER_ID);
                holder.iconFavorite.setText("🤍");
                Toast.makeText(context, "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addFavorite(product.getId(), DEFAULT_USER_ID);
                holder.iconFavorite.setText("❤️");
                Toast.makeText(context, "Agregado a favoritos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void updateData(List<Product> newProducts) {
        this.productList = newProducts;
        notifyDataSetChanged();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView title, price, iconFavorite;
        ImageView image;
        CardView favoriteCard;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewTitle);
            price = itemView.findViewById(R.id.textViewPrice);
            image = itemView.findViewById(R.id.imageViewProduct);
            iconFavorite = itemView.findViewById(R.id.iconFavorite);
            favoriteCard = itemView.findViewById(R.id.favoriteCard);
        }
    }
}
