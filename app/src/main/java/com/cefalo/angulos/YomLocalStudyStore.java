package com.cefalo.angulos;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Android-only patient/study store used through the native WebView bridge.
 * Payloads are encrypted at rest and remain on this device. Nothing is sent
 * to the web server or to a developer-controlled service.
 */
public final class YomLocalStudyStore {
    private static final String TAG = "YomLocalStudyStore";
    private static final String PREFS = "yom_dental_local_records_v1";
    private static final String IDS = "record_ids";
    private static final int SCHEMA = 1;

    private YomLocalStudyStore() {}

    private static SharedPreferences prefs(Context context)
            throws GeneralSecurityException, java.io.IOException {
        MasterKey key = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        return EncryptedSharedPreferences.create(
                context,
                PREFS,
                key,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public static synchronized JSONObject save(
            Context context, JSONObject input
    ) throws Exception {
        if (input == null) throw new IllegalArgumentException("Falta el análisis.");
        String patient = input.optString("patientName", "").trim();
        String module = input.optString("module", "").trim();
        String title = input.optString("title", "").trim();
        String payload = input.optString("payload", "");
        if (patient.isEmpty()) throw new IllegalArgumentException("Escribe el nombre o identificador del paciente.");
        if (module.isEmpty()) throw new IllegalArgumentException("No se identificó el módulo.");
        if (payload.isEmpty()) throw new IllegalArgumentException("El análisis está vacío.");

        String id = input.optString("id", UUID.randomUUID().toString());
        long now = System.currentTimeMillis();
        JSONObject row = new JSONObject();
        row.put("schema", SCHEMA);
        row.put("id", id);
        row.put("patientName", patient);
        row.put("patientId", input.optString("patientId", ""));
        row.put("module", module);
        row.put("title", title.isEmpty() ? module : title);
        row.put("updatedAt", now);
        row.put("createdAt", input.optLong("createdAt", now));
        row.put("payload", payload);

        SharedPreferences store = prefs(context);
        List<String> ids = new ArrayList<>(store.getStringSet(IDS, Collections.emptySet()));
        if (!ids.contains(id)) ids.add(id);

        boolean ok = store.edit()
                .putString("record_" + id, row.toString())
                .putStringSet(IDS, new java.util.HashSet<>(ids))
                .commit();
        if (!ok) throw new IllegalStateException("Android no pudo guardar el análisis.");
        return new JSONObject(row.toString());
    }

    public static synchronized JSONArray list(Context context, String query)
            throws Exception {
        SharedPreferences store = prefs(context);
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        List<JSONObject> rows = new ArrayList<>();
        for (String id : store.getStringSet(IDS, Collections.emptySet())) {
            String raw = store.getString("record_" + id, null);
            if (raw == null) continue;
            try {
                JSONObject row = new JSONObject(raw);
                String patient = row.optString("patientName", "").toLowerCase(java.util.Locale.ROOT);
                String title = row.optString("title", "").toLowerCase(java.util.Locale.ROOT);
                String module = row.optString("module", "").toLowerCase(java.util.Locale.ROOT);
                if (q.isEmpty() || patient.contains(q) || title.contains(q) || module.contains(q)) {
                    row.remove("payload");
                    rows.add(row);
                }
            } catch (JSONException e) {
                Log.w(TAG, "Skipping invalid local record " + id, e);
            }
        }
        rows.sort((a,b) -> Long.compare(b.optLong("updatedAt"), a.optLong("updatedAt")));
        JSONArray result = new JSONArray();
        for (JSONObject row : rows) result.put(row);
        return result;
    }

    public static synchronized JSONObject load(Context context, String id)
            throws Exception {
        String raw = prefs(context).getString("record_" + id, null);
        if (raw == null) return null;
        return new JSONObject(raw);
    }

    public static synchronized boolean delete(Context context, String id)
            throws Exception {
        SharedPreferences store = prefs(context);
        java.util.Set<String> ids = new java.util.HashSet<>(
                store.getStringSet(IDS, Collections.emptySet())
        );
        ids.remove(id);
        return store.edit().remove("record_" + id).putStringSet(IDS, ids).commit();
    }

    public static synchronized boolean deleteAll(Context context)
            throws Exception {
        SharedPreferences store = prefs(context);
        return store.edit().clear().commit();
    }

    public static synchronized int count(Context context) throws Exception {
        return prefs(context).getStringSet(IDS, Collections.emptySet()).size();
    }
}
