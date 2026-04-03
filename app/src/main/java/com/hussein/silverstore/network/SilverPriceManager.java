package com.hussein.silverstore.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.hussein.silverstore.models.SilverPriceResponse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SilverPriceManager {

    private static final String TAG = "SilverPriceManager";
    private static final String PREFS_NAME = "silver_price_prefs";
    private static final String KEY_LAST_PRICE = "last_silver_price";
    private static final String KEY_LAST_UPDATE = "last_update_time";
    private static final long UPDATE_INTERVAL_MS = 60_000L; // 60 seconds

    // Troy ounce conversion constant
    public static final double TROY_OUNCE_GRAMS = 31.1034768;
    public static final double PROFIT_MARGIN = 0.10; // 10%

    private static SilverPriceManager instance;
    private Context context;
    private Handler handler;
    private Runnable updateRunnable;
    private double currentPrice = 0.0;
    private PriceUpdateListener listener;

    public interface PriceUpdateListener {
        void onPriceUpdated(double priceUSD, String formattedTime);
        void onPriceUpdateFailed(double lastKnownPrice);
    }

    private SilverPriceManager(Context context) {
        this.context = context.getApplicationContext();
        this.handler = new Handler(Looper.getMainLooper());
        loadCachedPrice();
    }

    public static SilverPriceManager getInstance(Context context) {
        if (instance == null) {
            instance = new SilverPriceManager(context);
        }
        return instance;
    }

    public void setListener(PriceUpdateListener listener) {
        this.listener = listener;
    }

    public void startAutoUpdate() {
        fetchPrice(); // immediate fetch
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                fetchPrice();
                handler.postDelayed(this, UPDATE_INTERVAL_MS);
            }
        };
        handler.postDelayed(updateRunnable, UPDATE_INTERVAL_MS);
    }

    public void stopAutoUpdate() {
        if (updateRunnable != null) {
            handler.removeCallbacks(updateRunnable);
        }
    }

    public void fetchPrice() {
        SilverPriceApi api = ApiClient.getSilverPriceApi();

        switch (ApiClient.API_OPTION) {
            case "OPTION_A":
                fetchOptionA(api);
                break;
            case "OPTION_B":
            case "OPTION_C":
            default:
                fetchOptionA(api); // default to free option
                break;
        }
    }

    private void fetchOptionA(SilverPriceApi api) {
        api.getSilverPriceMetalsLive().enqueue(new Callback<SilverPriceResponse[]>() {
            @Override
            public void onResponse(Call<SilverPriceResponse[]> call, Response<SilverPriceResponse[]> response) {
                if (response.isSuccessful() && response.body() != null && response.body().length > 0) {
                    double price = response.body()[0].getSilverPriceUSD();
                    if (price > 0) {
                        handlePriceSuccess(price);
                        return;
                    }
                }
                handlePriceFailure();
            }

            @Override
            public void onFailure(Call<SilverPriceResponse[]> call, Throwable t) {
                Log.e(TAG, "Price fetch failed: " + t.getMessage());
                handlePriceFailure();
            }
        });
    }

    private void handlePriceSuccess(double price) {
        currentPrice = price;
        savePrice(price);
        String time = new SimpleDateFormat("HH:mm", new Locale("ar")).format(new Date());
        if (listener != null) listener.onPriceUpdated(price, time);
        Log.d(TAG, "Silver price updated: $" + price);
    }

    private void handlePriceFailure() {
        if (listener != null) listener.onPriceUpdateFailed(currentPrice);
    }

    private void savePrice(double price) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putFloat(KEY_LAST_PRICE, (float) price)
                .putLong(KEY_LAST_UPDATE, System.currentTimeMillis())
                .apply();
    }

    private void loadCachedPrice() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentPrice = prefs.getFloat(KEY_LAST_PRICE, 0f);
    }

    public double getCurrentPrice() { return currentPrice; }

    /**
     * Calculate price for given grams WITH 10% margin
     */
    public double calculatePriceWithMargin(double grams) {
        if (currentPrice <= 0) return 0;
        double pricePerGram = currentPrice / TROY_OUNCE_GRAMS;
        double raw = grams * pricePerGram;
        return raw * (1 + PROFIT_MARGIN);
    }

    public double getPricePerGram() {
        if (currentPrice <= 0) return 0;
        return currentPrice / TROY_OUNCE_GRAMS;
    }

    public double getMarginAmount(double rawAmount) {
        return rawAmount * PROFIT_MARGIN;
    }
}
