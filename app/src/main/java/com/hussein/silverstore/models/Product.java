package com.hussein.silverstore.models;

import com.google.firebase.firestore.DocumentId;

public class Product {

    public static final String CATEGORY_BULLION = "bullion";
    public static final String CATEGORY_ACCESSORY = "accessory";

    @DocumentId
    private String productId;
    private String name;
    private String category;
    private double weightGrams;
    private String origin;
    private boolean active;
    private String imageRes; // local drawable name (optional)

    public Product() {}

    public Product(String productId, String name, String category, double weightGrams, String origin, boolean active) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.weightGrams = weightGrams;
        this.origin = origin;
        this.active = active;
    }

    // Getters & Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getWeightGrams() { return weightGrams; }
    public void setWeightGrams(double weightGrams) { this.weightGrams = weightGrams; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getImageRes() { return imageRes; }
    public void setImageRes(String imageRes) { this.imageRes = imageRes; }

    public boolean isBullion() { return CATEGORY_BULLION.equals(category); }
    public boolean isAccessory() { return CATEGORY_ACCESSORY.equals(category); }
}
