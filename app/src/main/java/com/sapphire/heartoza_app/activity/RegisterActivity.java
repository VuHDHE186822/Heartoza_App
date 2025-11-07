package com.sapphire.heartoza_app.activity;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;
import com.sapphire.heartoza_app.data.dto.auth.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText txtName, txtEmail, txtPhone, txtPassword;
    private Button btnRegister; private TextView lblStatus;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtPhone = findViewById(R.id.txtPhone);
        txtPassword = findViewById(R.id.txtPassword);
        btnRegister = findViewById(R.id.btnRegister);
        lblStatus = findViewById(R.id.lblStatus);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private boolean validPassword(String pw){
        if (pw==null || pw.length()<8) return false;
        boolean hasD=false, hasL=false;
        for(char c:pw.toCharArray()){ if(Character.isDigit(c)) hasD=true; if(Character.isLetter(c)) hasL=true; }
        return hasD && hasL;
    }

    private void doRegister(){
        String name = txtName.getText().toString().trim();
        String email = txtEmail.getText().toString().trim();
        String phone = txtPhone.getText().toString().trim();
        String pw = txtPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show(); return;
        }
        if (!validPassword(pw)){
            Toast.makeText(this, "Mật khẩu ≥8 ký tự, gồm chữ & số", Toast.LENGTH_SHORT).show(); return;
        }

        lblStatus.setText("Đang đăng ký...");
        btnRegister.setEnabled(false);

        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.register(new RegisterRequest(name, email, phone, pw))
                .enqueue(new Callback<MessageResponse>() {
                    @Override public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                        btnRegister.setEnabled(true);
                        if (res.isSuccessful()){
                            Toast.makeText(RegisterActivity.this, res.body()!=null?res.body().message:"Đăng ký thành công. Hãy kiểm tra email.", Toast.LENGTH_LONG).show();
                            finish(); // quay lại login
                        } else {
                            Toast.makeText(RegisterActivity.this, "Đăng ký thất bại: " + res.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override public void onFailure(Call<MessageResponse> call, Throwable t) {
                        btnRegister.setEnabled(true);
                        Toast.makeText(RegisterActivity.this, "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
