package com.palomagb.petcaretracker.network;

import com.palomagb.petcaretracker.model.PetTip;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface PetTipsApi {
    @GET("tips_mascotas.json")
    Call<List<PetTip>> getTips();
}