package com.sapphire.heartoza_app.ui.profile;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;

import java.util.*;

public class AddressDialog {

    public interface Callback { void onSave(AddressDto a); }

    public static void show(Context ctx, AddressDto seed, Callback cb, @Nullable AddressDto editing){
        View v = LayoutInflater.from(ctx).inflate(R.layout.dialog_address, null, false);

        EditText edtFullName = v.findViewById(R.id.edtFullName);
        EditText edtPhone    = v.findViewById(R.id.edtPhone);
        EditText edtLine1    = v.findViewById(R.id.edtLine1);
        Spinner spProvince   = v.findViewById(R.id.spProvince);
        Spinner spWard       = v.findViewById(R.id.spWard);
        EditText edtCountry  = v.findViewById(R.id.edtCountry);
        EditText edtPostal   = v.findViewById(R.id.edtPostal);
        CheckBox chkDefault  = v.findViewById(R.id.chkDefault);

        // Seed form
        edtFullName.setText(n(seed.fullName));
        edtPhone.setText(n(seed.phone));
        edtLine1.setText(n(seed.line1));
        edtCountry.setText(n(seed.country!=null?seed.country:"Vietnam"));
        edtPostal.setText(n(seed.postalCode));
        chkDefault.setChecked(seed.isDefault != null && seed.isDefault);

        // Load dataset từ assets
        Map<String, List<String>> dataset = VNAddressRepo.get(ctx); // provinceName -> wards
        final List<String> provinces = new ArrayList<>(dataset.keySet());
        if (provinces.isEmpty()) {
            provinces.addAll(Arrays.asList("Thành phố Hà Nội", "Thành phố Hồ Chí Minh"));
        }

        final Map<String, List<String>> finalDataset = dataset; // clone để dùng trong inner class


        // Province adapter
        ArrayAdapter<String> pAdap = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, provinces);
        spProvince.setAdapter(pAdap);

        // Tìm index province theo seed.city (so sánh ignore-case + trim)
        int pIdx = indexOfIgnoreCase(provinces, n(seed.city));
        if (pIdx < 0) pIdx = 0;
        spProvince.setSelection(pIdx);

        // Ward adapter theo province đang chọn
        List<String> firstWards = dataset.getOrDefault(provinces.get(pIdx), Collections.emptyList());
        ArrayAdapter<String> wAdap = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, firstWards);
        spWard.setAdapter(wAdap);

        // Chọn ward theo seed.district
        int wIdx = indexOfIgnoreCase(firstWards, n(seed.district));
        if (wIdx < 0 && !firstWards.isEmpty()) wIdx = 0;
        if (wIdx >= 0) spWard.setSelection(wIdx);

        spProvince.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String p = provinces.get(position);
                List<String> wards = finalDataset.getOrDefault(p, Collections.emptyList());
                ArrayAdapter<String> w2 = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, wards);
                spWard.setAdapter(w2);

                int idx = indexOfIgnoreCase(wards, n(seed.district));
                if (idx >= 0) spWard.setSelection(idx);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });


        new MaterialAlertDialogBuilder(ctx)
                .setTitle(editing!=null? "Sửa địa chỉ" : "Thêm địa chỉ")
                .setView(v)
                .setNegativeButton("Huỷ", null)
                .setPositiveButton(editing!=null? "Lưu" : "Thêm", (d, w) -> {
                    String phone = edtPhone.getText().toString().trim();
                    if (!phone.matches("^[0-9+()\\s-]{8,}$")) {
                        Toast.makeText(ctx, "Vui lòng nhập số điện thoại hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    AddressDto a = new AddressDto();
                    a.fullName = edtFullName.getText().toString().trim();
                    a.line1 = edtLine1.getText().toString().trim();
                    a.city = spProvince.getSelectedItem() != null ? spProvince.getSelectedItem().toString() : "";
                    a.district = spWard.getSelectedItem() != null ? spWard.getSelectedItem().toString() : "";
                    a.country = edtCountry.getText().toString().trim();
                    a.postalCode = edtPostal.getText().toString().trim();
                    a.phone = phone;
                    a.isDefault = chkDefault.isChecked();
                    cb.onSave(a);
                })
                .show();
    }

    private static String n(String s){ return s==null? "": s.trim(); }
    private static int indexOfIgnoreCase(List<String> list, String val){
        if (val==null || val.isEmpty()) return -1;
        for (int i=0;i<list.size();i++){
            if (list.get(i)!=null && list.get(i).trim().equalsIgnoreCase(val)) return i;
        }
        return -1;
    }
}
