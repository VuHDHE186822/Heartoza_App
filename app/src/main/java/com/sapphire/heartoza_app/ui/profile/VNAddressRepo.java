package com.sapphire.heartoza_app.ui.profile;

import android.content.Context;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Đọc 1 lần từ assets/vn_address.json và cache vào bộ nhớ.
 * Trả về: Map<ProvinceName, List<WardName>>
 */
public final class VNAddressRepo {
    private static Map<String, List<String>> CACHE; // provinceName -> wards (sorted)

    private VNAddressRepo(){}

    public static synchronized Map<String, List<String>> get(Context ctx) {
        if (CACHE != null) return CACHE;

        Map<String, String> provCodeToName = new LinkedHashMap<>();
        Map<String, List<String>> wardsByProvCode = new HashMap<>();

        try (InputStream is = ctx.getAssets().open("vn_address.json");
             InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {

            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonArray()) {
                CACHE = Collections.emptyMap();
                return CACHE;
            }

            JsonArray arr = root.getAsJsonArray();
            for (JsonElement el : arr) {
                if (!el.isJsonObject()) continue;
                JsonObject obj = el.getAsJsonObject();
                String type = s(obj, "type");
                if (!"table".equalsIgnoreCase(type)) continue;

                String name = s(obj, "name");
                JsonArray data = obj.getAsJsonArray("data");
                if (data == null) continue;

                // Provinces
                if ("provinces".equalsIgnoreCase(name)) {
                    for (JsonElement it : data) {
                        if (!it.isJsonObject()) continue;
                        JsonObject p = it.getAsJsonObject();
                        String code = s(p, "province_code");
                        String pname = s(p, "name");
                        if (!code.isEmpty() && !pname.isEmpty()) {
                            provCodeToName.put(code, pname);
                        }
                    }
                }

                // Wards
                if ("wards".equalsIgnoreCase(name)) {
                    for (JsonElement it : data) {
                        if (!it.isJsonObject()) continue;
                        JsonObject w = it.getAsJsonObject();
                        String code = s(w, "province_code");
                        String wname = s(w, "name");
                        if (code.isEmpty() || wname.isEmpty()) continue;
                        wardsByProvCode.computeIfAbsent(code, k -> new ArrayList<>()).add(wname);
                    }
                }
            }

            // Ghép: provinceName -> sorted(wards)
            Map<String, List<String>> map = new LinkedHashMap<>();
            for (Map.Entry<String, String> e : provCodeToName.entrySet()) {
                String provCode = e.getKey();
                String provName = e.getValue();
                List<String> wards = new ArrayList<>(wardsByProvCode.getOrDefault(provCode, Collections.emptyList()));
                wards.sort(String::compareToIgnoreCase);
                map.put(provName, wards);
            }

            // Sắp xếp tỉnh theo alphabet (tuỳ thích)
            Map<String, List<String>> sorted = new TreeMap<>(String::compareToIgnoreCase);
            sorted.putAll(map);

            CACHE = Collections.unmodifiableMap(sorted);
            return CACHE;

        } catch (Exception ex) {
            // Fallback nếu lỗi file/parse
            CACHE = Collections.emptyMap();
            return CACHE;
        }
    }

    private static String s(JsonObject o, String key) {
        JsonElement v = o.get(key);
        return v == null || v.isJsonNull() ? "" : v.getAsString().trim();
    }
}
