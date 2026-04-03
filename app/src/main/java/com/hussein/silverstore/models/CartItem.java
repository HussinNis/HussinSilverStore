package com.hussein.silverstore.models;

public class CartItem {

    private String productId;
    private String name;
    private int qty;
    private double weightGrams;
    private String category;
    private double pricePerGram; // snapshot at time of adding
    private boolean isWeightOrder; // from calculator

    public CartItem() {}

    public CartItem(String productId, String name, int qty, double weightGrams, String category) {
        this.productId = productId;
        this.name = name;
        this.qty = qty;
        this.weightGrams = weightGrams;
        this.category = category;
        this.isWeightOrder = false;
    }

    // For calculator weight orders
    public CartItem(String productId, String name, double weightGrams, double pricePerGram) {
        this.productId = productId;
        this.name = name;
        this.qty = 1;
        this.weightGrams = weightGrams;
        this.pricePerGram = pricePerGram;
        this.category = "weight_order";
        this.isWeightOrder = true;
    }

    // Getters & Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getWeightGrams() { return weightGrams; }
    public void setWeightGrams(double weightGrams) { this.weightGrams = weightGrams; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPricePerGram() { return pricePerGram; }
    public void setPricePerGram(double pricePerGram) { this.pricePerGram = pricePerGram; }

    public boolean isWeightOrder() { return isWeightOrder; }
    public void setWeightOrder(boolean weightOrder) { isWeightOrder = weightOrder; }

    public double getTotalWeight() { return weightGrams * qty; }
}
