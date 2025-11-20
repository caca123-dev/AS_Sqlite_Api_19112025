package com.example.as_sqlite_api_19112025.models;

public class Favorite {
    private int id;
    private int productId;
    private int userId;
    private long timestamp;
    private boolean isSynced;
    
    // Para mostrar info del producto en la lista
    private Product product;

    public Favorite() {
    }

    public Favorite(int productId, int userId) {
        this.productId = productId;
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
        this.isSynced = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSynced() {
        return isSynced;
    }

    public void setSynced(boolean synced) {
        isSynced = synced;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}

