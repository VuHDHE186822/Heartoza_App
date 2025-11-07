package com.sapphire.heartoza_app.ui.profile;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.sapphire.heartoza_app.R;
import com.sapphire.heartoza_app.core.ApiClient;
import com.sapphire.heartoza_app.data.api.AuthApi;
import com.sapphire.heartoza_app.data.dto.auth.MessageResponse;
import com.sapphire.heartoza_app.data.dto.auth.SessionDto;

import java.util.ArrayList;
import java.util.List;

import retrofit2.*;

public class SessionsFragment extends Fragment {

    private RecyclerView rv; private SessionsAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        return inf.inflate(R.layout.fragment_sessions, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        rv = v.findViewById(R.id.rvSessions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SessionsAdapter();
        rv.setAdapter(adapter);
        load();
    }

    private void load(){
        AuthApi api = ApiClient.get(requireContext()).create(AuthApi.class);
        api.sessions().enqueue(new Callback<List<SessionDto>>() {
            @Override public void onResponse(Call<List<SessionDto>> call, Response<List<SessionDto>> res) {
                if (res.isSuccessful() && res.body()!=null){
                    adapter.setItems(res.body());
                } else Toast.makeText(requireContext(),"Không tải được phiên",Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(Call<List<SessionDto>> call, Throwable t) {
                Toast.makeText(requireContext(),"Lỗi: "+t.getMessage(),Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class SessionsAdapter extends RecyclerView.Adapter<VH>{
        List<SessionDto> data = new ArrayList<>();
        void setItems(List<SessionDto> d){ data = d; notifyDataSetChanged(); }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vType) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_session, p, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int i) {
            SessionDto s = data.get(i);
            h.txtInfo.setText(
                    "UA: "+(s.userAgent==null?"":s.userAgent)+
                            "\nIP: "+(s.ip==null?"":s.ip)+
                            "\nTạo: "+(s.createdAt==null?"":s.createdAt)+
                            "\nHết hạn: "+(s.expiresAt==null?"":s.expiresAt)+
                            (s.revokedAt!=null?("\nThu hồi: "+s.revokedAt):"")
            );
            h.btnRevoke.setEnabled(s.revokedAt==null);
            h.btnRevoke.setOnClickListener(v -> revoke(s.refreshTokenId));
        }
        @Override public int getItemCount(){ return data.size(); }
    }
    private void revoke(int id){
        AuthApi api = ApiClient.get(requireContext()).create(AuthApi.class);
        api.revokeSession(id).enqueue(new Callback<MessageResponse>() {
            @Override public void onResponse(Call<MessageResponse> call, Response<MessageResponse> res) {
                if (res.isSuccessful()){
                    Toast.makeText(requireContext(),"Đã thu hồi",Toast.LENGTH_SHORT).show();
                    load();
                } else Toast.makeText(requireContext(),"Thất bại: "+res.code(),Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(Call<MessageResponse> call, Throwable t) {
                Toast.makeText(requireContext(),"Lỗi: "+t.getMessage(),Toast.LENGTH_SHORT).show();
            }
        });
    }
    static class VH extends RecyclerView.ViewHolder{
        TextView txtInfo; Button btnRevoke;
        VH(@NonNull View v){ super(v);
            txtInfo = v.findViewById(R.id.txtInfo);
            btnRevoke = v.findViewById(R.id.btnRevoke);
        }
    }
}
