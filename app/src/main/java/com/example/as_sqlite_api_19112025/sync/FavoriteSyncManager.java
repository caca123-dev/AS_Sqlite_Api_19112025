package com.example.as_sqlite_api_19112025.sync;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.Toast;

import com.example.as_sqlite_api_19112025.database.DatabaseHelper;
import com.example.as_sqlite_api_19112025.models.Favorite;
import com.example.as_sqlite_api_19112025.network.ApiClient;
import com.example.as_sqlite_api_19112025.network.PlatziApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoriteSyncManager {
    
    private static final String TAG = "FavoriteSyncManager";
    private Context context;
    private DatabaseHelper dbHelper;
    private PlatziApiService apiService;

    public FavoriteSyncManager(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
        this.apiService = ApiClient.getClient().create(PlatziApiService.class);
    }

    public void syncFavorites() {
        if (!isNetworkAvailable()) {
            Log.d(TAG, "No hay conexión a Internet, sincronización pospuesta");
            return;
        }

        List<Favorite> unsyncedFavorites = dbHelper.getUnsyncedFavorites();
        
        if (unsyncedFavorites.isEmpty()) {
            Log.d(TAG, "No hay favoritos pendientes de sincronizar");
            return;
        }

        Log.d(TAG, "Sincronizando " + unsyncedFavorites.size() + " favoritos...");

        for (Favorite favorite : unsyncedFavorites) {
            syncSingleFavorite(favorite);
        }
    }

    private void syncSingleFavorite(Favorite favorite) {
        Call<Favorite> call = apiService.addFavorite(favorite.getUserId(), favorite);
        
        call.enqueue(new Callback<Favorite>() {
            @Override
            public void onResponse(Call<Favorite> call, Response<Favorite> response) {
                if (response.isSuccessful()) {
                    // Marcar como sincronizado
                    dbHelper.markFavoriteAsSynced(favorite.getId());
                    Log.d(TAG, "Favorito " + favorite.getProductId() + " sincronizado correctamente");
                } else {
                    Log.w(TAG, "Error al sincronizar favorito " + favorite.getProductId() + 
                            ": código " + response.code());
                    // Nota: La API de Platzi fake no soporta estos endpoints realmente,
                    // por lo que es normal recibir 404. En producción, esto funcionaría
                    // con tu backend real.
                }
            }

            @Override
            public void onFailure(Call<Favorite> call, Throwable t) {
                Log.e(TAG, "Error de red al sincronizar favorito " + 
                        favorite.getProductId() + ": " + t.getMessage());
                // En caso de error, el favorito permanecerá como no sincronizado
                // y se intentará sincronizar en el próximo intento
            }
        });
    }

    public void syncFavoritesWithToast() {
        if (!isNetworkAvailable()) {
            Toast.makeText(context, "Sin conexión a Internet", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Favorite> unsyncedFavorites = dbHelper.getUnsyncedFavorites();
        
        if (unsyncedFavorites.isEmpty()) {
            Toast.makeText(context, "Favoritos sincronizados", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(context, "Sincronizando " + unsyncedFavorites.size() + 
                " favoritos...", Toast.LENGTH_SHORT).show();
        
        syncFavorites();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = 
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        
        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        }
        
        return false;
    }
}

