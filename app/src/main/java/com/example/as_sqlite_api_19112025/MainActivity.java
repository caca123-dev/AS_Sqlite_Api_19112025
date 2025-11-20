package com.example.as_sqlite_api_19112025;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.as_sqlite_api_19112025.adapters.ProductAdapter;
import com.example.as_sqlite_api_19112025.models.Product;
import com.example.as_sqlite_api_19112025.network.ApiClient;
import com.example.as_sqlite_api_19112025.network.PlatziApiService;
import com.example.as_sqlite_api_19112025.sync.FavoriteSyncManager;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private ExtendedFloatingActionButton fabAdd;
    private CardView favoritesButton;
    private FavoriteSyncManager syncManager;
    private PlatziApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        apiService = ApiClient.getClient().create(PlatziApiService.class);
        syncManager = new FavoriteSyncManager(this);
        
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        favoritesButton = findViewById(R.id.favoritesButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this, new ArrayList<>(), product -> {
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProductFormActivity.class);
            startActivity(intent);
        });

        favoritesButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        fetchProductsFromApi();
        
        // Sincronizar favoritos automáticamente al iniciar
        syncManager.syncFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchProductsFromApi();
        // Sincronizar favoritos cuando se vuelve a la actividad
        syncManager.syncFavorites();
    }

    private void fetchProductsFromApi() {
        Call<List<Product>> call = apiService.getProducts();

        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateData(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "Error al obtener productos de API", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}