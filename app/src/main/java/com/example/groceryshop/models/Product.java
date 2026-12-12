package com.example.groceryshop.models;

public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int imageResId;
    private String description;
    private int stockQuantity;
    private boolean featured;
    private boolean favorite;

    public Product() {
    }

    public Product(int id, String name, String category, double price, int imageResId,
                   String description, int stockQuantity, boolean featured, boolean favorite) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.imageResId = imageResId;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.featured = featured;
        this.favorite = favorite;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}
