package com.sapphire.heartoza_app.data.api;

import com.sapphire.heartoza_app.data.dto.auth.*;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;
import com.sapphire.heartoza_app.data.dto.profile.UserProfileDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface AuthApi {

    @POST("api/Auth/login")
    Call<LoginResponse> login(@Body LoginRequest req);

    @POST("api/Auth/register")
    Call<MessageResponse> register(@Body RegisterRequest req);


    @POST("api/Auth/refresh")
    Call<RefreshResponse> refresh(@Body RefreshRequest req);

    @POST("api/Auth/logout")
    Call<MessageResponse> logout(@Body RefreshRequest req); // cần refreshToken hiện tại

    @POST("api/Auth/logout-all")
    Call<MessageResponse> logoutAll();

    @POST("api/Auth/forgot")
    Call<MessageResponse> forgot(@Body ForgotRequest req);

    @POST("api/Auth/reset")
    Call<MessageResponse> reset(@Body ResetRequest req);

    @POST("api/Auth/resend-verify")
    Call<MessageResponse> resendVerify(@Body ForgotRequest req); // dùng email

    @GET("api/Auth/verify-email")
    Call<MessageResponse> verifyEmail(@Query("token") String token);

    @GET("api/Auth/sessions")
    Call<List<SessionDto>> sessions();

    @POST("api/Auth/sessions/{id}/revoke")
    Call<MessageResponse> revokeSession(@Path("id") int id);
}
