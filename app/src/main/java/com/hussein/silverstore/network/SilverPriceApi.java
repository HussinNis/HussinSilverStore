package com.hussein.silverstore.network;

import com.hussein.silverstore.models.SilverPriceResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.Header;

/**
 * Silver price API interface.
 *
 * =====================================================
 * SUPPORTED API OPTIONS (choose one in ApiClient.java):
 * =====================================================
 *
 * OPTION A: metals.live (FREE, no key needed)
 *   BASE_URL = "https://api.metals.live/v1/"
 *   Endpoint: GET /spot/silver
 *   Returns: [{ "silver": 24.50 }]
 *
 * OPTION B: ExchangeRate-API (free tier available)
 *   BASE_URL = "https://v6.exchangerate-api.com/v6/YOUR_KEY/"
 *   Endpoint: GET /latest/USD
 *   Returns: { "rates": { "XAG": 0.041 } }
 *
 * OPTION C: Metals-API.com
 *   BASE_URL = "https://metals-api.com/api/"
 *   Endpoint: GET /latest?access_key=KEY&base=USD&symbols=XAG
 *   Returns: { "rates": { "XAG": 0.041 } }
 *
 * =====================================================
 */
public interface SilverPriceApi {

    /**
     * Option A: metals.live - FREE, recommended for testing
     * Returns array, use [0].silver
     */
    @GET("spot/silver")
    Call<SilverPriceResponse[]> getSilverPriceMetalsLive();

    /**
     * Option B/C: Rate-based APIs
     */
    @GET("latest/USD")
    Call<SilverPriceResponse> getSilverPriceByRates(
            @Query("access_key") String apiKey
    );

    /**
     * Option C: Metals-API specific endpoint
     */
    @GET("latest")
    Call<SilverPriceResponse> getSilverPriceMetalsApi(
            @Query("access_key") String apiKey,
            @Query("base") String base,
            @Query("symbols") String symbols
    );
}
