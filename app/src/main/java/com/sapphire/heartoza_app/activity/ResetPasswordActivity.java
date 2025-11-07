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
import com.sapphire.heartoza_app.data.dto.auth.ResetRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText edtToken, edtNew, edtConfirm;
    private Button btnReset;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_reset_password);

        edtToken = findViewById(R.id.edtToken);
        edtNew = findViewById(R.id.edtNewPassword);
        edtConfirm = findViewById(R.id.edtConfirmPassword);
        btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> doReset());
    }

    private void doReset() {
        String token = edtToken.getText().toString().trim();
        String pw = edtNew.getText().toString();
        String pw2 = edtConfirm.getText().toString();

        if (token.isEmpty()) { toast("Vui lòng dán token."); return; }
        if (pw.length() < 8) { toast("Mật khẩu mới tối thiểu 8 ký tự."); return; }
        if (!pw.matches(".*[A-Za-z].*") || !pw.matches(".*\\d.*")) { toast("Mật khẩu cần có cả chữ và số."); return; }
        if (!pw.equals(pw2)) { toast("Xác nhận mật khẩu không khớp."); return; }

        btnReset.setEnabled(false);
        AuthApi api = ApiClient.get(this).create(AuthApi.class);
        api.reset(new ResetRequest(token, pw)).enqueue(new Callback<MessageResponse>() {
            @Override public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                btnReset.setEnabled(true);
                if (res.isSuccessful()) {
                    toast(res.body()!=null ? res.body().message : "Đặt lại mật khẩu thành công.");
                    finish();
                } else {
                    toast("Thất bại: " + res.code());
                }
            }
            @Override public void onFailure(Call<MessageResponse> call, Throwable t) {
                btnReset.setEnabled(true);
                toast("Lỗi mạng: " + t.getMessage());
            }
        });
    }

    private void toast(String m){ Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
