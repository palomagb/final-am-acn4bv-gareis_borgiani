package com.palomagb.petcaretracker.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://raw.githubusercontent.com/palomagb/final-am-acn4bv-gareis_borgiani/main/";
    private static PetTipsApi api;

    public static PetTipsApi getApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(PetTipsApi.class);
        }
        return api;
    }
}