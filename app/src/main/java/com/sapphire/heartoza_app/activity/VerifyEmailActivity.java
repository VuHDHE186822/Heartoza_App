package com.sapphire.heartoza_app.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyEmailActivity extends AppCompatActivity {

    private EditText txtToken;
    private Button btnVerify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_email);

        txtToken = findViewById(R.id.txtToken);
        btnVerify = findViewById(R.id.btnVerify);

        btnVerify.setOnClickListener(v -> doVerify());
    }

    private void doVerify() {
        String token = txtToken.getText().toString().trim();
        if (token.isEmpty()) {
            Toast.makeText(this, "Vui lòng dán token xác thực từ email.", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.verifyEmail(token).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                if (res.isSuccessful()) {
                    String msg = res.body() != null ? res.body().message : "Xác thực thành công.";
                    Toast.makeText(VerifyEmailActivity.this, msg, Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(VerifyEmailActivity.this,
                            "Thất bại (" + res.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                Toast.makeText(VerifyEmailActivity.this,
                        "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
