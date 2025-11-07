package com.sapphire.heartoza_app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.ForgotRequest;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText edtEmail;
    private Button btnSend, btnHaveToken;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_forgot_password);

        edtEmail = findViewById(R.id.edtEmail);
        btnSend = findViewById(R.id.btnSend);
        btnHaveToken = findViewById(R.id.btnHaveToken);

        btnSend.setOnClickListener(v -> doSend());
        btnHaveToken.setOnClickListener(v ->
                startActivity(new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class))
        );
    }

    private void doSend() {
        String email = edtEmail.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        btnSend.setEnabled(false);

        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.forgot(new ForgotRequest(email)).enqueue(new Callback<MessageResponse>() {
            @Override public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                btnSend.setEnabled(true);
                if (res.isSuccessful()) {
                    String msg = res.body()!=null ? res.body().message : "Nếu email hợp lệ, hướng dẫn đã được gửi.";
                    Toast.makeText(ForgotPasswordActivity.this, msg, Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Thất bại: " + res.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<MessageResponse> call, Throwable t) {
                btnSend.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
