package com.hussein.silverstore.models;

import com.google.gson.annotations.SerializedName;

/**
 * Response model for silver price API.
 * Supports multiple API formats - adjust based on your chosen provider.
 *
 * Option A: metals.live / metals-api.com format
 * Option B: exchangerate-api.com with XAG
 * Option C: Custom format
 */
public class SilverPriceResponse {

    // Format for metals.live: { "silver": 24.50 }
    @SerializedName("silver")
    private double silver;

    // Format for some APIs: { "price": 24.50, "currency": "USD" }
    @SerializedName("price")
    private double price;

    // Format for rates-based APIs: { "rates": { "XAG": 0.041 } }
    @SerializedName("rates")
    private Rates rates;

    // Format: { "result": "success", "XAG": 24.50 }
    @SerializedName("XAG")
    private double xag;

    @SerializedName("result")
    private String result;

    @SerializedName("timestamp")
    private long timestamp;

    public SilverPriceResponse() {}

    /**
     * Get the silver price in USD per troy ounce.
     * Tries multiple field formats.
     */
    public double getSilverPriceUSD() {
        if (silver > 0) return silver;
        if (price > 0) return price;
        if (xag > 0) return xag;
        if (rates != null && rates.getXag() > 0) {
            // Convert from USD/XAG rate to price per oz
            return 1.0 / rates.getXag();
        }
        return 0;
    }

    public double getSilver() { return silver; }
    public void setSilver(double silver) { this.silver = silver; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Rates getRates() { return rates; }
    public void setRates(Rates rates) { this.rates = rates; }

    public double getXag() { return xag; }
    public void setXag(double xag) { this.xag = xag; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public static class Rates {
        @SerializedName("XAG")
        private double xag;

        public double getXag() { return xag; }
        public void setXag(double xag) { this.xag = xag; }
    }
}
