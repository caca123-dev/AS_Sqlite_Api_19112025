package com.example.as_sqlite_api_19112025;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.as_sqlite_api_19112025.adapters.FavoriteAdapter;
import com.example.as_sqlite_api_19112025.database.DatabaseHelper;
import com.example.as_sqlite_api_19112025.models.Product;
import com.example.as_sqlite_api_19112025.network.ApiClient;
import com.example.as_sqlite_api_19112025.network.PlatziApiService;
import com.example.as_sqlite_api_19112025.sync.FavoriteSyncManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFavorites;
    private FavoriteAdapter adapter;
    private DatabaseHelper dbHelper;
    private FavoriteSyncManager syncManager;
    private PlatziApiService apiService;
    private LinearLayout emptyStateLayout;
    private TextView favoriteCountText;
    private CardView backButton;
    private static final int DEFAULT_USER_ID = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        dbHelper = new DatabaseHelper(this);
        syncManager = new FavoriteSyncManager(this);
        apiService = ApiClient.getClient().create(PlatziApiService.class);
        
        recyclerViewFavorites = findViewById(R.id.recyclerViewFavorites);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        favoriteCountText = findViewById(R.id.favoriteCountText);
        backButton = findViewById(R.id.backButton);

        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
        
        loadFavorites();
        
        backButton.setOnClickListener(v -> finish());
        
        // Sincronizar favoritos al abrir la pantalla
        syncManager.syncFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        List<Integer> favoriteIds = dbHelper.getFavoriteProductIds(DEFAULT_USER_ID);
        
        if (favoriteIds.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            recyclerViewFavorites.setVisibility(View.GONE);
            favoriteCountText.setText("0 favoritos");
        } else {
            fetchFavoritesFromApi(favoriteIds);
        }
    }

    private void fetchFavoritesFromApi(List<Integer> favoriteIds) {
        Call<List<Product>> call = apiService.getProducts();
        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Set<Integer> idsSet = new HashSet<>(favoriteIds);
                    Map<Integer, Product> productMap = new HashMap<>();
                    for (Product product : response.body()) {
                        if (idsSet.contains(product.getId())) {
                            productMap.put(product.getId(), product);
                        }
                    }

                    List<Product> orderedFavorites = new ArrayList<>();
                    for (int id : favoriteIds) {
                        if (productMap.containsKey(id)) {
                            orderedFavorites.add(productMap.get(id));
                        }
                    }

                    if (orderedFavorites.isEmpty()) {
                        emptyStateLayout.setVisibility(View.VISIBLE);
                        recyclerViewFavorites.setVisibility(View.GONE);
                        favoriteCountText.setText("0 favoritos");
                        return;
                    }

                    emptyStateLayout.setVisibility(View.GONE);
                    recyclerViewFavorites.setVisibility(View.VISIBLE);
                    int count = orderedFavorites.size();
                    favoriteCountText.setText(count + (count == 1 ? " favorito" : " favoritos"));

                    adapter = new FavoriteAdapter(FavoritesActivity.this, orderedFavorites,
                            product -> {
                                Intent intent = new Intent(FavoritesActivity.this, ProductDetailActivity.class);
                                intent.putExtra("product_id", product.getId());
                                startActivity(intent);
                            },
                            FavoritesActivity.this::loadFavorites);

                    recyclerViewFavorites.setAdapter(adapter);
                } else {
                    Toast.makeText(FavoritesActivity.this, "No se pudieron cargar los favoritos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(FavoritesActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

