package com.sapphire.heartoza_app.core;

import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.*;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private final TokenStore store;
    private final AuthApi refreshApi;

    public AuthInterceptor(TokenStore store, AuthApi refreshApi) {
        this.store = store; this.refreshApi = refreshApi;
    }

    @Override public Response intercept(Chain chain) throws IOException {
        Request req = chain.request();
        Request.Builder b = req.newBuilder().addHeader("Accept","application/json");

        String atk = store.getAccessToken();
        if (atk != null) b.header("Authorization", "Bearer " + atk);

        Response first = chain.proceed(b.build());
        if (first.code() != 401) return first;

        String rtk = store.getRefreshToken();
        if (rtk == null) return first;

        try {
            retrofit2.Response<RefreshResponse> r = refreshApi.refresh(new RefreshRequest(rtk)).execute();
            if (r.isSuccessful() && r.body()!=null && r.body().token != null) {
                store.setAccessToken(r.body().token);                 // <-- dùng token
                if (r.body().refreshToken != null) store.setRefreshToken(r.body().refreshToken);
                first.close();
                Request retry = req.newBuilder()
                        .header("Authorization", "Bearer " + store.getAccessToken())
                        .build();
                return chain.proceed(retry);
            }
        } catch (Exception ignore) { }
        return first;
    }
}
