package com.example.as_sqlite_api_19112025.network;

import com.example.as_sqlite_api_19112025.models.Favorite;
import com.example.as_sqlite_api_19112025.models.Product;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface PlatziApiService {

    @GET("products")
    Call<List<Product>> getProducts();

    @GET("products/{id}")
    Call<Product> getProduct(@Path("id") int id);

    @POST("products")
    Call<Product> createProduct(@Body Product product);

    @PUT("products/{id}")
    Call<Product> updateProduct(@Path("id") int id, @Body Product product);

    @DELETE("products/{id}")
    Call<Boolean> deleteProduct(@Path("id") int id);
    
    // Endpoints de favoritos (simulados - la API real de Platzi no los tiene)
    // En producción, estos endpoints deberían apuntar a tu backend real
    @POST("users/{userId}/favorites")
    Call<Favorite> addFavorite(@Path("userId") int userId, @Body Favorite favorite);
    
    @DELETE("users/{userId}/favorites/{productId}")
    Call<Boolean> removeFavorite(@Path("userId") int userId, @Path("productId") int productId);
    
    @GET("users/{userId}/favorites")
    Call<List<Favorite>> getFavorites(@Path("userId") int userId);
}
