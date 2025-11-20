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

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {

    private List<Product> favoriteProducts;
    private Context context;
    private OnItemClickListener listener;
    private OnFavoriteRemovedListener removeListener;
    private DatabaseHelper dbHelper;
    private static final int DEFAULT_USER_ID = 1;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    public interface OnFavoriteRemovedListener {
        void onFavoriteRemoved();
    }

    public FavoriteAdapter(Context context, List<Product> favoriteProducts, 
                          OnItemClickListener listener, OnFavoriteRemovedListener removeListener) {
        this.context = context;
        this.favoriteProducts = favoriteProducts;
        this.listener = listener;
        this.removeListener = removeListener;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Product product = favoriteProducts.get(position);
        holder.title.setText(product.getTitle());
        holder.price.setText("$" + product.getPrice());

        if (product.getImages() != null && !product.getImages().isEmpty()) {
            String imageUrl = product.getImages().get(0);
            if (imageUrl.startsWith("[\"")) {
                imageUrl = imageUrl.replace("[\"", "").replace("\"]", "");
            }
            Picasso.get().load(imageUrl).placeholder(android.R.drawable.ic_menu_gallery).into(holder.image);
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Siempre mostrar como favorito (corazón rojo)
        holder.iconFavorite.setText("❤️");

        // Click en el item completo
        holder.itemView.setOnClickListener(v -> listener.onItemClick(product));
        
        // Click en el botón de favorito para eliminarlo
        holder.favoriteCard.setOnClickListener(v -> {
            dbHelper.removeFavorite(product.getId(), DEFAULT_USER_ID);
            favoriteProducts.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, favoriteProducts.size());
            Toast.makeText(context, "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
            
            // Notificar que se eliminó un favorito
            if (removeListener != null) {
                removeListener.onFavoriteRemoved();
            }
        });
    }

    @Override
    public int getItemCount() {
        return favoriteProducts.size();
    }

    public void updateData(List<Product> newFavorites) {
        this.favoriteProducts = newFavorites;
        notifyDataSetChanged();
    }

    public static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        TextView title, price, iconFavorite;
        ImageView image;
        CardView favoriteCard;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewTitle);
            price = itemView.findViewById(R.id.textViewPrice);
            image = itemView.findViewById(R.id.imageViewProduct);
            iconFavorite = itemView.findViewById(R.id.iconFavorite);
            favoriteCard = itemView.findViewById(R.id.favoriteCard);
        }
    }
}

