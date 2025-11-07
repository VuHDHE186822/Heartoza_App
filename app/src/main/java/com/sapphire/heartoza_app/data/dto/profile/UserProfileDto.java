package com.sapphire.heartoza_app.data.dto.profile;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserProfileDto {

    @SerializedName(value = "userId", alternate = {"UserId"})
    public Integer userId;

    @SerializedName(value = "email", alternate = {"Email"})
    public String email;

    @SerializedName(value = "fullName", alternate = {"FullName"})
    public String fullName;

    @SerializedName(value = "phone", alternate = {"Phone"})
    public String phone;

    @SerializedName(value = "role", alternate = {"Role"})
    public String role;

    @SerializedName(value = "isActive", alternate = {"IsActive"})
    public Boolean isActive;

    @SerializedName(value = "createdAt", alternate = {"CreatedAt"})
    public String createdAt;

    @SerializedName(value = "lastLoginAt", alternate = {"LastLoginAt"})
    public String lastLoginAt;

    @SerializedName(value = "avatar", alternate = {"Avatar"})
    public Avatar avatar;

    @SerializedName(value = "addresses", alternate = {"Addresses"})
    public List<AddressDto> addresses;

    @SerializedName(value = "defaultAddressId", alternate = {"DefaultAddressId"})
    public Integer defaultAddressId;

    public static class Avatar {
        @SerializedName(value = "url", alternate = {"Url"})
        public String url;

        @SerializedName(value = "mediaId", alternate = {"MediaId"})
        public Long mediaId;
    }

    // update profile
    public static class UpdateProfileRequest {
        public String fullName;
        public String phone;
        public UpdateProfileRequest(String fullName, String phone){
            this.fullName = fullName; this.phone = phone;
        }
    }

    public static class ExternalAvatarRequest {
        public String url; public boolean asPrimary = true;
        public ExternalAvatarRequest(String url){ this.url = url; }
    }
}
