package com.saveetha.physiocure;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface GeminiApi {

    @Headers({
            "Content-Type: application/json",
            "X-goog-api-key: AIzaSyB_Eh3mY9h7yyV3LD7Oso4_gENdbA565mQ"
    })
    @POST("v1beta/models/gemini-2.0-flash:generateContent")
    Call<GeminiResponse> generateContent(@Body GeminiRequest request);
}

