package com.example.as_sqlite_api_19112025;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.as_sqlite_api_19112025.database.DatabaseHelper;
import com.example.as_sqlite_api_19112025.models.Product;
import com.example.as_sqlite_api_19112025.network.ApiClient;
import com.example.as_sqlite_api_19112025.network.PlatziApiService;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private TextView title, price, description;
    private ImageView image;
    private Button btnEdit, btnDelete;
    private DatabaseHelper dbHelper;
    private PlatziApiService apiService;
    private int productId;
    private Product product;
    private static final int DEFAULT_USER_ID = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = new DatabaseHelper(this);
        apiService = ApiClient.getClient().create(PlatziApiService.class);
        
        title = findViewById(R.id.textViewDetailTitle);
        price = findViewById(R.id.textViewDetailPrice);
        description = findViewById(R.id.textViewDetailDescription);
        image = findViewById(R.id.imageViewDetail);
        btnEdit = findViewById(R.id.buttonEdit);
        btnDelete = findViewById(R.id.buttonDelete);

        productId = getIntent().getIntExtra("product_id", -1);
        if (productId != -1) {
            loadProductFromApi();
        } else {
            finish();
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, ProductFormActivity.class);
            intent.putExtra("product_id", productId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> deleteProduct());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProductFromApi();
    }

    private void loadProductFromApi() {
        Call<Product> call = apiService.getProduct(productId);
        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    product = response.body();
                    title.setText(product.getTitle());
                    price.setText("$" + product.getPrice());
                    description.setText(product.getDescription());

                    if (product.getImages() != null && !product.getImages().isEmpty()) {
                        String imageUrl = product.getImages().get(0);
                        if (imageUrl.startsWith("[\"")) {
                            imageUrl = imageUrl.replace("[\"", "").replace("\"]", "");
                        }
                        Picasso.get().load(imageUrl)
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(image);
                    }
                } else {
                    Toast.makeText(ProductDetailActivity.this, "No se pudo cargar el producto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteProduct() {
        Call<Boolean> call = apiService.deleteProduct(productId);
        
        call.enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful()) {
                    dbHelper.removeFavorite(productId, DEFAULT_USER_ID);
                    Toast.makeText(ProductDetailActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Error al eliminar en API", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
