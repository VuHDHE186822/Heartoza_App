package com.sapphire.heartoza_app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.core.TokenStore;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.ForgotRequest;
import com.sapphire.heartoza_app.data.dto.auth.LoginRequest;
import com.sapphire.heartoza_app.data.dto.auth.LoginResponse;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText txtEmail, txtPassword;
    private Button btnLogin;
    private TextView lblStatus, lnkRegister, lnkForgot, lnkResendVerify, lnkVerifyToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        lblStatus = findViewById(R.id.lblStatus);
        lnkRegister = findViewById(R.id.lnkRegister);
        lnkForgot = findViewById(R.id.lnkForgot);
        lnkResendVerify = findViewById(R.id.lnkResendVerify);
        lnkVerifyToken = findViewById(R.id.lnkVerifyToken);

        btnLogin.setOnClickListener(v -> doLogin());

        // mở Register
        lnkRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        // mở Forgot password
        lnkForgot.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class))
        );

        // gửi lại email xác thực
        lnkResendVerify.setOnClickListener(v -> resendVerify());

        // mở màn hình xác thực bằng token
        lnkVerifyToken.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, VerifyEmailActivity.class))
        );
    }

    private void resendVerify() {
        String email = txtEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "Nhập email vào ô đăng nhập rồi bấm Gửi lại xác thực", Toast.LENGTH_LONG).show();
            return;
        }

        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.resendVerify(new ForgotRequest(email)).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                if (res.isSuccessful()) {
                    Toast.makeText(LoginActivity.this,
                            res.body() != null ? res.body().message : "Đã gửi hướng dẫn (nếu email hợp lệ/chưa xác thực).",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Thất bại: " + res.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void doLogin() {
        String email = txtEmail.getText().toString().trim();
        String password = txtPassword.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        lblStatus.setText("Đang đăng nhập...");
        btnLogin.setEnabled(false);

        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.login(new LoginRequest(email, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> res) {
                btnLogin.setEnabled(true);

                if (!res.isSuccessful() || res.body() == null) {
                    lblStatus.setText("Đăng nhập thất bại: " + res.code());
                    Toast.makeText(LoginActivity.this, "Đăng nhập thất bại", Toast.LENGTH_SHORT).show();
                    return;
                }

                LoginResponse body = res.body();
                try {
                    TokenStore ts = new TokenStore(LoginActivity.this);
                    ts.setAccessToken(body.token);
                    ts.setRefreshToken(body.refreshToken);
                } catch (Exception e) {
                    lblStatus.setText("Lỗi lưu token");
                    Toast.makeText(LoginActivity.this, "Không thể lưu thông tin đăng nhập", Toast.LENGTH_SHORT).show();
                    return;
                }

                String name = (body.fullName != null && !body.fullName.isEmpty()) ? body.fullName : "bạn";
                lblStatus.setText("Đăng nhập thành công!");
                Toast.makeText(LoginActivity.this, "Welcome " + name, Toast.LENGTH_SHORT).show();

                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                lblStatus.setText("Lỗi kết nối: " + t.getMessage());
                Toast.makeText(LoginActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
