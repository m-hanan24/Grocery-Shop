package com.example.groceryshop.models;

public class Category {
    private String name;
    private int iconResId;
    private int productCount;
    private int backgroundColorResId;

    public Category(String name, int iconResId, int productCount, int backgroundColorResId) {
        this.name = name;
        this.iconResId = iconResId;
        this.productCount = productCount;
        this.backgroundColorResId = backgroundColorResId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public int getProductCount() {
        return productCount;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }

    public int getBackgroundColorResId() {
        return backgroundColorResId;
    }

    public void setBackgroundColorResId(int backgroundColorResId) {
        this.backgroundColorResId = backgroundColorResId;
    }
}
