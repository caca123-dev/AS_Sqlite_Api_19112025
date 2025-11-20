package com.example.as_sqlite_api_19112025.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.as_sqlite_api_19112025.models.Favorite;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PlatziStore.db";
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_FAVORITES = "favorites";
    private static final String COLUMN_FAV_ID = "id";
    private static final String COLUMN_FAV_PRODUCT_ID = "product_id";
    private static final String COLUMN_FAV_USER_ID = "user_id";
    private static final String COLUMN_FAV_TIMESTAMP = "timestamp";
    private static final String COLUMN_FAV_IS_SYNCED = "is_synced";

    // Tabla antigua que ya no se usa pero se elimina al actualizar
    private static final String TABLE_OLD_PRODUCTS = "products";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createFavoritesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_FAVORITES + " (" +
                COLUMN_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_FAV_PRODUCT_ID + " INTEGER, " +
                COLUMN_FAV_USER_ID + " INTEGER, " +
                COLUMN_FAV_TIMESTAMP + " INTEGER, " +
                COLUMN_FAV_IS_SYNCED + " INTEGER DEFAULT 0, " +
                "UNIQUE(" + COLUMN_FAV_PRODUCT_ID + ", " + COLUMN_FAV_USER_ID + "))";
        db.execSQL(createFavoritesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_OLD_PRODUCTS);
            onCreate(db);
        }
    }

    public void addFavorite(int productId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAV_PRODUCT_ID, productId);
        values.put(COLUMN_FAV_USER_ID, userId);
        values.put(COLUMN_FAV_TIMESTAMP, System.currentTimeMillis());
        values.put(COLUMN_FAV_IS_SYNCED, 0);
        
        db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }
    
    public void removeFavorite(int productId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FAVORITES, 
                COLUMN_FAV_PRODUCT_ID + " = ? AND " + COLUMN_FAV_USER_ID + " = ?",
                new String[]{String.valueOf(productId), String.valueOf(userId)});
        db.close();
    }
    
    public boolean isFavorite(int productId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES, null,
                COLUMN_FAV_PRODUCT_ID + " = ? AND " + COLUMN_FAV_USER_ID + " = ?",
                new String[]{String.valueOf(productId), String.valueOf(userId)},
                null, null, null);
        
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }
    
    public List<Integer> getFavoriteProductIds(int userId) {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_FAVORITES,
                new String[]{COLUMN_FAV_PRODUCT_ID},
                COLUMN_FAV_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                COLUMN_FAV_TIMESTAMP + " DESC");

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAV_PRODUCT_ID)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return ids;
    }
    
    public List<Favorite> getUnsyncedFavorites() {
        List<Favorite> unsyncedFavorites = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_FAVORITES, null,
                COLUMN_FAV_IS_SYNCED + " = 0", null, null, null, null);
        
        if (cursor.moveToFirst()) {
            do {
                Favorite favorite = new Favorite();
                favorite.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAV_ID)));
                favorite.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAV_PRODUCT_ID)));
                favorite.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAV_USER_ID)));
                favorite.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_FAV_TIMESTAMP)));
                favorite.setSynced(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAV_IS_SYNCED)) == 1);
                
                unsyncedFavorites.add(favorite);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return unsyncedFavorites;
    }
    
    public void markFavoriteAsSynced(int favoriteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAV_IS_SYNCED, 1);
        
        db.update(TABLE_FAVORITES, values, COLUMN_FAV_ID + " = ?",
                new String[]{String.valueOf(favoriteId)});
        db.close();
    }
}
