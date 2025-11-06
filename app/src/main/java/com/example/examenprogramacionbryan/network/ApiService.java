package com.example.examenprogramacionbryan.network;

import com.example.examenprogramacionbryan.database.LogApp;

import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Url;

public interface ApiService {

    @Multipart
    @POST
    Call<Void> uploadClientData(@Url String url, @Part("json_data") RequestBody clientData, @Part List<MultipartBody.Part> photos);

    @Multipart
    @POST
    Call<Void> uploadClientWithFiles(@Url String url, @Part("json_data") RequestBody clientData, @Part MultipartBody.Part zipFile);

    @POST
    Call<Void> syncLogs(@Url String url, @Body List<LogApp> logs);

}
