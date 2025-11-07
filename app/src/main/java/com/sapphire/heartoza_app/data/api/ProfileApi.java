package com.sapphire.heartoza_app.data.api;

import com.sapphire.heartoza_app.data.dto.profile.AddressDto;
import com.sapphire.heartoza_app.data.dto.profile.UserProfileDto;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ProfileApi {

    // ===== Profile =====
    @GET("api/Profile/me")
    Call<UserProfileDto> me();

    @PUT("api/Profile/me")
    Call<Void> updateProfile(@Body UserProfileDto.UpdateProfileRequest body);

    @POST("api/Profile/change-password")
    Call<Void> changePassword(@Body ChangePasswordRequest body);

    // ===== Addresses =====
    @POST("api/Profile/addresses")
    Call<Void> addAddress(@Body AddressDto body); // BE trả { message, addressId } - nếu cần, đổi sang ResponseBody để đọc

    @PUT("api/Profile/addresses/{id}")
    Call<Void> updateAddress(@Path("id") int id, @Body AddressDto body);

    @DELETE("api/Profile/addresses/{id}")
    Call<Void> deleteAddress(@Path("id") int id);

    @POST("api/Profile/addresses/{id}/set-default")
    Call<Void> setDefault(@Path("id") int id);

    // ===== Avatar =====
    @Multipart
    @POST("api/Profile/avatar/upload")
    Call<Void> uploadAvatar(@Part MultipartBody.Part file); // BE trả { message, mediaId, url }

    @POST("api/Profile/avatar/external")
    Call<Void> addExternalAvatar(@Body UserProfileDto.ExternalAvatarRequest body);

    class ChangePasswordRequest {
        public String currentPassword;
        public String newPassword;

        public ChangePasswordRequest(String c, String n) {
            currentPassword = c;
            newPassword = n;
        }
    }

}
