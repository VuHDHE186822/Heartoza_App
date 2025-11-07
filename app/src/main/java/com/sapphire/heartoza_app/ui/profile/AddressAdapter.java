package com.sapphire.heartoza_app.ui.profile;

import android.view.*;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.data.dto.profile.AddressDto;
import java.util.*;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.VH> {

    public interface Listener {
        void onEdit(AddressDto a);
        void onDelete(AddressDto a);
        void onSetDefault(AddressDto a);
    }

    private final List<AddressDto> items;
    private final Listener listener;

    public AddressAdapter(List<AddressDto> items, Listener l){
        this.items = items != null ? items : new ArrayList<>(); this.listener = l;
    }

    public void setItems(List<AddressDto> list){
        items.clear(); if (list != null) items.addAll(list); notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_address, p, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        AddressDto a = items.get(i);
        h.tvName.setText(a.fullName);
        h.tvLine1.setText(a.line1);
        h.tvCity.setText(a.district + ", " + a.city);
        h.tvCountry.setText(a.country + (a.postalCode!=null && !a.postalCode.isEmpty() ? " • " + a.postalCode : ""));
        h.tvPhone.setText(a.phone);

        h.badgeDefault.setVisibility(a.isDefault!=null && a.isDefault ? View.VISIBLE : View.GONE);
        h.btnSetDefault.setVisibility(a.isDefault!=null && a.isDefault ? View.GONE : View.VISIBLE);

        h.btnSetDefault.setOnClickListener(v -> listener.onSetDefault(a));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(a));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(a));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvLine1, tvCity, tvCountry, tvPhone, badgeDefault;
        Button btnEdit, btnDelete, btnSetDefault;
        VH(View v){
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvLine1 = v.findViewById(R.id.tvLine1);
            tvCity = v.findViewById(R.id.tvCity);
            tvCountry = v.findViewById(R.id.tvCountry);
            tvPhone = v.findViewById(R.id.tvPhone);
            badgeDefault = v.findViewById(R.id.badgeDefault);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
            btnSetDefault = v.findViewById(R.id.btnSetDefault);
        }
    }
}
