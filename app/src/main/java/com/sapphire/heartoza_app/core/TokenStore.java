package com.sapphire.heartoza_app.core;

import android.content.Context;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

public class TokenStore {
    private final android.content.SharedPreferences sp;

    public TokenStore(Context ctx) throws Exception {
        String masterKey = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
        sp = EncryptedSharedPreferences.create(
                "secure_prefs", masterKey, ctx,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
    }
    public void setAccessToken(String v){ sp.edit().putString("atk", v).apply(); }
    public String getAccessToken(){ return sp.getString("atk", null); }
    public void setRefreshToken(String v){ sp.edit().putString("rtk", v).apply(); }
    public String getRefreshToken(){ return sp.getString("rtk", null); }
    public void clear(){ sp.edit().clear().apply(); }
}

