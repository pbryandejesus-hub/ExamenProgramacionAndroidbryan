package com.example.examenprogramacionbryan.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit = null;

    public static ApiService getClient() {
        if (retrofit == null) {
            // Usamos una URL base temporal. Retrofit la requiere, pero la sobreescribiremos
            // dinámicamente en la interfaz ApiService con la anotación @Url.
            retrofit = new Retrofit.Builder()
                    .baseUrl("https://webhook.site/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
