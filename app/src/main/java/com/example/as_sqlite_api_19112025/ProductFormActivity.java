package com.example.as_sqlite_api_19112025;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.as_sqlite_api_19112025.models.Product;
import com.example.as_sqlite_api_19112025.network.ApiClient;
import com.example.as_sqlite_api_19112025.network.PlatziApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductFormActivity extends AppCompatActivity {

    private EditText etTitle, etPrice, etDescription, etImageUrl;
    private Button btnSave;
    private int productId = -1;
    private Product product;
    private PlatziApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_form);

        apiService = ApiClient.getClient().create(PlatziApiService.class);

        etTitle = findViewById(R.id.editTextTitle);
        etPrice = findViewById(R.id.editTextPrice);
        etDescription = findViewById(R.id.editTextDescription);
        etImageUrl = findViewById(R.id.editTextImageUrl);
        btnSave = findViewById(R.id.buttonSave);

        productId = getIntent().getIntExtra("product_id", -1);
        if (productId != -1) {
            loadProductDataFromApi();
        }

        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void loadProductDataFromApi() {
        Call<Product> call = apiService.getProduct(productId);
        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> call, Response<Product> response) {
                if (response.isSuccessful() && response.body() != null) {
                    product = response.body();
                    etTitle.setText(product.getTitle());
                    etPrice.setText(String.valueOf(product.getPrice()));
                    etDescription.setText(product.getDescription());
                    if (product.getImages() != null && !product.getImages().isEmpty()) {
                        etImageUrl.setText(product.getImages().get(0));
                    }
                } else {
                    Toast.makeText(ProductFormActivity.this, "No se pudo cargar el producto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Product> call, Throwable t) {
                Toast.makeText(ProductFormActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveProduct() {
        String title = etTitle.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (title.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Título y precio son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        List<String> images = new ArrayList<>();
        if (!imageUrl.isEmpty()) {
            images.add(imageUrl);
        } else {
            images.add("https://placeimg.com/640/480/any"); // Default image
        }

        Product newProduct = new Product();
        newProduct.setTitle(title);
        newProduct.setPrice(price);
        newProduct.setDescription(description);
        newProduct.setCategoryId(1); // Default category
        newProduct.setImages(images);

        if (productId == -1) {
            Call<Product> call = apiService.createProduct(newProduct);
            call.enqueue(new Callback<Product>() {
                @Override
                public void onResponse(Call<Product> call, Response<Product> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ProductFormActivity.this, "Producto creado", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(ProductFormActivity.this, "Error al crear en API", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Product> call, Throwable t) {
                    Toast.makeText(ProductFormActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            newProduct.setId(productId);

            Call<Product> call = apiService.updateProduct(productId, newProduct);
            call.enqueue(new Callback<Product>() {
                @Override
                public void onResponse(Call<Product> call, Response<Product> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(ProductFormActivity.this, "Producto editado exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(ProductFormActivity.this, "Error al editar en API", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Product> call, Throwable t) {
                    Toast.makeText(ProductFormActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
