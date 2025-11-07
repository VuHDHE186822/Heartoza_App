package com.sapphire.heartoza_app.ui.profile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.ProfileApi;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;
import com.sapphire.heartoza_app.data.dto.profile.UserProfileDto;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.*;

public class ProfileFragment extends Fragment {

    private ImageView ivAvatar;
    private TextView tvEmail, tvRole;
    private TextInputEditText edtFullName, edtPhone;
    private View btnSave, btnChangePassword, btnUploadAvatar, btnAddAddress;
    private RecyclerView rvAddresses;
    private AddressAdapter addressAdapter;

    private ProfileApi api;
    private UserProfileDto me;

    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Nullable
    @Override public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b){
        return inf.inflate(R.layout.fragment_profile, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        api = ApiClient.get(requireContext()).create(ProfileApi.class);

        ivAvatar = v.findViewById(R.id.ivAvatar);
        tvEmail = v.findViewById(R.id.tvEmail);
        tvRole = v.findViewById(R.id.tvRole);
        edtFullName = v.findViewById(R.id.edtFullName);
        edtPhone = v.findViewById(R.id.edtPhone);
        btnSave = v.findViewById(R.id.btnSave);
        btnChangePassword = v.findViewById(R.id.btnChangePassword);
        btnUploadAvatar = v.findViewById(R.id.btnUploadAvatar);
        btnAddAddress = v.findViewById(R.id.btnAddAddress);

        rvAddresses = v.findViewById(R.id.rvAddresses);
        rvAddresses.setLayoutManager(new LinearLayoutManager(requireContext()));
        addressAdapter = new AddressAdapter(new ArrayList<>(), new AddressAdapter.Listener() {
            @Override public void onEdit(AddressDto a) { openAddressDialog(a); }
            @Override public void onDelete(AddressDto a) { deleteAddress(a.addressId); }
            @Override public void onSetDefault(AddressDto a) { setDefaultAddress(a.addressId); }
        });
        rvAddresses.setAdapter(addressAdapter);

        btnSave.setOnClickListener(view -> updateProfile());
        btnAddAddress.setOnClickListener(view -> openAddressDialog(null));
        btnUploadAvatar.setOnClickListener(view -> chooseImage());
        btnChangePassword.setOnClickListener(view -> showChangePasswordDialog());

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                res -> {
                    if (res.getResultCode() == Activity.RESULT_OK && res.getData()!=null) {
                        Uri uri = res.getData().getData();
                        if (uri != null) uploadAvatar(uri);
                    }
                });

        loadProfile();
    }

    private void loadProfile() {
        api.me().enqueue(new Callback<UserProfileDto>() {
            @Override public void onResponse(Call<UserProfileDto> call, Response<UserProfileDto> res) {
                if (!res.isSuccessful() || res.body()==null) { toast("Không tải được hồ sơ"); return; }
                me = res.body();
                bindProfile(me);
            }
            @Override public void onFailure(Call<UserProfileDto> call, Throwable t) { toast("Lỗi mạng"); }
        });
    }

    private void bindProfile(UserProfileDto me){
        tvEmail.setText(me.email != null ? me.email : "");
        tvRole.setText(me.role != null ? me.role : "");
        edtFullName.setText(me.fullName != null ? me.fullName : "");
        edtPhone.setText(me.phone != null ? me.phone : "");

        // ✅ Dùng biến avatar đã khai báo, không phải avatarUrl
        String avatar = (me.avatar!=null && !TextUtils.isEmpty(me.avatar.url)) ? me.avatar.url : null;

        Glide.with(this)
                .load(avatar)
                .circleCrop()
                .error(R.drawable.avatar_placeholder)
                .into(ivAvatar);

        addressAdapter.setItems(me.addresses != null ? me.addresses : new ArrayList<>());
    }

    private void updateProfile() {
        String name = val(edtFullName);
        String phone = val(edtPhone);
        api.updateProfile(new UserProfileDto.UpdateProfileRequest(name, phone))
                .enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> call, Response<Void> res) {
                        if (res.isSuccessful()) { toast("Đã lưu thay đổi ✨"); loadProfile(); }
                        else toast("Cập nhật thất bại");
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng"); }
                });
    }

    private void chooseImage(){
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        pickImageLauncher.launch(Intent.createChooser(i, "Chọn ảnh đại diện"));
    }

    private void uploadAvatar(Uri uri){
        try {
            // Nếu anh chưa có FileUtil, tạo file tạm từ ContentResolver
            File file = createTempFileFromUri(uri);
            if (file == null) { toast("Không đọc được file ảnh"); return; }

            RequestBody req = RequestBody.create(file, MediaType.parse("image/*"));
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", file.getName(), req);

            api.uploadAvatar(part).enqueue(new Callback<Void>() {
                @Override public void onResponse(Call<Void> call, Response<Void> res) {
                    if (res.isSuccessful()) { toast("Đã cập nhật ảnh đại diện"); loadProfile(); }
                    else toast("Tải ảnh thất bại");
                }
                @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng khi tải ảnh"); }
            });
        } catch (Exception e) {
            toast("Không đọc được file ảnh");
        }
    }

    // Tạo file tạm từ Uri (nếu anh chưa có FileUtil)
    private @Nullable File createTempFileFromUri(Uri uri){
        try {
            String name = "avatar_" + System.currentTimeMillis() + ".jpg";
            File tmp = new File(requireContext().getCacheDir(), name);
            try (InputStream in = requireContext().getContentResolver().openInputStream(uri);
                 OutputStream out = requireContext().openFileOutput(name, 0)) {
                if (in == null) return null;
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
            }
            // FileOutputStream ở openFileOutput lưu vào /data/data/<pkg>/files/
            // chuyển về File trong cache để dùng cho MultipartBody
            File f2 = new File(requireContext().getFilesDir(), name);
            File dest = new File(requireContext().getCacheDir(), name);
            if (f2.renameTo(dest)) return dest;
            return f2.exists() ? f2 : null;
        } catch (Exception e){
            return null;
        }
    }

    private void openAddressDialog(@Nullable AddressDto editing){
        AddressDialog.show(requireContext(),
                editing != null ? editing : AddressDto.createEmpty(me!=null?me.fullName:"", me!=null?me.phone:""),
                new AddressDialog.Callback() {
                    @Override public void onSave(AddressDto a) {
                        if (editing == null) addAddress(a); else updateAddress(editing.addressId, a);
                    }
                },
                editing
        );
    }

    private void addAddress(AddressDto a){
        api.addAddress(a).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> res) {
                if (res.isSuccessful()) { toast("Đã thêm địa chỉ"); loadProfile(); }
                else toast("Thêm địa chỉ thất bại");
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng"); }
        });
    }

    private void updateAddress(int id, AddressDto a){
        api.updateAddress(id, a).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> res) {
                if (res.isSuccessful()) { toast("Đã cập nhật địa chỉ"); loadProfile(); }
                else toast("Cập nhật địa chỉ thất bại");
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng"); }
        });
    }

    private void deleteAddress(int id){
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xoá địa chỉ")
                .setMessage("Bạn có chắc muốn xoá địa chỉ này?")
                .setPositiveButton("Xoá", (d, w) -> {
                    api.deleteAddress(id).enqueue(new Callback<Void>() {
                        @Override public void onResponse(Call<Void> call, Response<Void> res) {
                            if (res.isSuccessful()) { toast("Đã xoá địa chỉ"); loadProfile(); }
                            else toast("Xoá thất bại");
                        }
                        @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng"); }
                    });
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void setDefaultAddress(int id){
        api.setDefault(id).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> res) {
                if (res.isSuccessful()) { toast("Đã đặt mặc định"); loadProfile(); }
                else toast("Thiết lập thất bại");
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { toast("Lỗi mạng"); }
        });
    }

    private static String val(TextInputEditText e){ return e.getText()!=null? e.getText().toString().trim(): ""; }
    private void toast(String m){ Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
    private void showChangePasswordDialog() {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null, false);
        EditText edtCur = view.findViewById(R.id.edtCurrent);
        EditText edtNew = view.findViewById(R.id.edtNew);
        EditText edtNew2 = view.findViewById(R.id.edtNew2);

        new AlertDialog.Builder(requireContext())
                .setTitle("Đổi mật khẩu")
                .setView(view)
                .setPositiveButton("Đổi", (d, w) -> {
                    String c = edtCur.getText().toString();
                    String n = edtNew.getText().toString();
                    String n2 = edtNew2.getText().toString();
                    if (n.length()<8 || !n.matches(".*[A-Za-z].*") || !n.matches(".*\\d.*")) {
                        Toast.makeText(requireContext(),"Mật khẩu mới tối thiểu 8 ký tự, gồm chữ & số.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!n.equals(n2)) {
                        Toast.makeText(requireContext(),"Xác nhận mật khẩu không khớp.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ProfileApi api = ApiClient.get(requireContext()).create(ProfileApi.class);
                    api.changePassword(new ProfileApi.ChangePasswordRequest(c, n))
                            .enqueue(new retrofit2.Callback<Void>() {
                                @Override public void onResponse(retrofit2.Call<Void> call,
                                                                 retrofit2.Response<Void> res) {
                                    if (res.isSuccessful()) {
                                        Toast.makeText(requireContext(),"Đổi mật khẩu thành công.", Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(requireContext(), "Thất bại: " + res.code(), Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                                    Toast.makeText(requireContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
