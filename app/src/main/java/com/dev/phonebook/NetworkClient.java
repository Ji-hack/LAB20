package com.dev.phonebook;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit instance.
 * BASE_URL must point to the machine running the PHP API.
 * Example: http://192.168.x.x/phonebook-api/api/
 */
public class NetworkClient {

    private static final String BASE_URL = "http://192.168.1.107/phonebook-api/api/";
    private static Retrofit instance;

    private NetworkClient() {}

    public static Retrofit getInstance() {
        if (instance == null) {
            instance = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return instance;
    }
}
