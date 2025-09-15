package com.saveetha.physiocure.api;

import com.google.gson.JsonObject;
import com.saveetha.physiocure.model.BasicResponse;
import com.saveetha.physiocure.model.LoginResponse;
import com.saveetha.physiocure.model.ProfileResponse;
import com.saveetha.physiocure.model.ProgressResponse;
import com.saveetha.physiocure.model.StatusResponse;
import com.saveetha.physiocure.model.UpdateProgressRequest;
import com.saveetha.physiocure.model.UpdateProgressResponse;
import com.saveetha.physiocure.model.UserModel;
import com.saveetha.physiocure.model.VideoResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("login.php")
    Call<LoginResponse> login(@Body JsonObject body);
    @POST("signup.php")
    Call<BasicResponse> signup(@Body JsonObject body);

    @GET("get_profile.php")
    Call<ProfileResponse> getProfile(@Query("user_id") int userId);

    @POST("update_profile.php")
    Call<JsonObject> updateUserProfile(@Body JsonObject body);

    @GET("get_progress_summary.php")
    Call<ProgressResponse> getProgressSummary(@Query("user_id") int userId);

    @Headers({"Content-Type: application/json"})
    @POST("get_exercise_videos.php")  // your PHP file path
    Call<VideoResponse> getVideos(@Body Map<String, Object> body);

    @Headers("Content-Type: application/json")
    @POST("update_progress.php")
    Call<UpdateProgressResponse> updateProgress(@Body UpdateProgressRequest request);

    @POST("forgot_password.php")
    Call<BasicResponse> forgotPassword(@Body JsonObject json);

    @POST("verify_otp.php")
    Call<BasicResponse> verifyOtp(@Body JsonObject json);

    @POST("reset_password.php")
    Call<BasicResponse> resetPassword(@Body JsonObject json);


}
