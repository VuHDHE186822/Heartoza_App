package com.sapphire.heartoza_app.data.dto.auth;

public class ResetRequest {
    public String token;
    public String newPassword;

    public ResetRequest(String token, String newPassword) {
        this.token = token;
        this.newPassword = newPassword;
    }
}
