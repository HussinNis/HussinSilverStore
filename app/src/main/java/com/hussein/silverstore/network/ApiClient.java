package com.hussein.silverstore.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    // =====================================================
    // CONFIGURE YOUR API HERE
    // =====================================================

    /**
     * Choose your API option:
     * OPTION_A = metals.live (FREE, no key)
     * OPTION_B = exchangerate-api.com
     * OPTION_C = metals-api.com
     */
    public static final String API_OPTION = "OPTION_A";

    // Base URLs for each option
    public static final String BASE_URL_OPTION_A = "https://api.metals.live/v1/";
    public static final String BASE_URL_OPTION_B = "https://v6.exchangerate-api.com/v6/";
    public static final String BASE_URL_OPTION_C = "https://metals-api.com/api/";

    // API Keys - replace with your actual key
    public static final String API_KEY_PLACEHOLDER = "YOUR_API_KEY_HERE";

    // Active base URL (change based on chosen option)
    private static final String ACTIVE_BASE_URL = BASE_URL_OPTION_A;

    // =====================================================

    private static Retrofit retrofit = null;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(ACTIVE_BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static SilverPriceApi getSilverPriceApi() {
        return getRetrofitInstance().create(SilverPriceApi.class);
    }
}
