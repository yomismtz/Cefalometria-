package com.cefalo.angulos;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Android-only local patient-study store.
 * Metadata is stored in EncryptedSharedPreferences; full study payloads
 * (including image data URLs when present) are encrypted as separate files
 * with an Android Keystore AES-256-GCM key.
 */
public final class YomLocalStudyStore {
    private static final String TAG = "YomLocalStudyStore";
    private static final String PREFS = "yom_dental_local_records_v2";
    private static final String IDS = "record_ids";
    private static final String KEY_ALIAS = "yom_dental_patient_records_aes_v1";
    private static final String DIRECTORY = "yom_dental_patient_records";
    private static final int SCHEMA = 2;
    private static final int GCM_TAG_BITS = 128;
    private static final int IV_LENGTH = 12;

    private YomLocalStudyStore() {}

    private static SharedPreferences prefs(Context context) throws Exception {
        MasterKey key = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        return EncryptedSharedPreferences.create(
                context, PREFS, key,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    private static SecretKey encryptionKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        if (keyStore.containsAlias(KEY_ALIAS)) {
            return ((KeyStore.SecretKeyEntry) keyStore.getEntry(KEY_ALIAS, null)).getSecretKey();
        }
        KeyGenerator generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build());
        return generator.generateKey();
    }

    private static File recordsDirectory(Context context) {
        File directory = new File(context.getFilesDir(), DIRECTORY);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("No se pudo preparar el almacenamiento local.");
        }
        return directory;
    }

    private static File recordFile(Context context, String id) {
        return new File(recordsDirectory(context), id + ".enc");
    }

    private static void writeEncrypted(Context context, String id, byte[] plain) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey());
        byte[] iv = cipher.getIV();
        byte[] encrypted = cipher.doFinal(plain);
        File target = recordFile(context, id);
        File temporary = new File(target.getParentFile(), id + ".tmp");
        try (FileOutputStream output = new FileOutputStream(temporary)) {
            output.write(iv);
            output.write(encrypted);
            output.getFD().sync();
        }
        if (target.exists() && !target.delete()) {
            temporary.delete();
            throw new IllegalStateException("No se pudo reemplazar el análisis.");
        }
        if (!temporary.renameTo(target)) {
            temporary.delete();
            throw new IllegalStateException("No se pudo finalizar el guardado del análisis.");
        }
    }

    private static byte[] readEncrypted(Context context, String id) throws Exception {
        File file = recordFile(context, id);
        if (!file.isFile()) throw new IllegalStateException("No se encontró el archivo del análisis.");
        byte[] all;
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            all = output.toByteArray();
        }
        if (all.length <= IV_LENGTH) throw new IllegalStateException("El archivo del análisis está dañado.");
        byte[] iv = new byte[IV_LENGTH];
        byte[] encrypted = new byte[all.length - IV_LENGTH];
        System.arraycopy(all, 0, iv, 0, IV_LENGTH);
        System.arraycopy(all, IV_LENGTH, encrypted, 0, encrypted.length);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, encryptionKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
        return cipher.doFinal(encrypted);
    }

    public static synchronized JSONObject save(Context context, JSONObject input) throws Exception {
        if (input == null) throw new IllegalArgumentException("Falta el análisis.");
        String patient = input.optString("patientName", "").trim();
        String module = input.optString("module", "").trim();
        String title = input.optString("title", "").trim();
        String payload = input.optString("payload", "");
        if (patient.isEmpty()) throw new IllegalArgumentException("Escribe el nombre o identificador del paciente.");
        if (module.isEmpty()) throw new IllegalArgumentException("No se identificó el módulo.");
        if (payload.isEmpty()) throw new IllegalArgumentException("El análisis está vacío.");

        String id = UUID.randomUUID().toString();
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

        JSONObject metadata = new JSONObject(row.toString());
        metadata.remove("payload");
        writeEncrypted(context, id, row.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));

        SharedPreferences store = prefs(context);
        Set<String> ids = new HashSet<>(store.getStringSet(IDS, Collections.emptySet()));
        ids.add(id);
        boolean ok = store.edit()
                .putString("meta_" + id, metadata.toString())
                .putStringSet(IDS, ids)
                .commit();
        if (!ok) {
            recordFile(context, id).delete();
            throw new IllegalStateException("Android no pudo registrar el análisis.");
        }
        return metadata;
    }

    public static synchronized JSONArray list(Context context, String query) throws Exception {
        SharedPreferences store = prefs(context);
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        List<JSONObject> rows = new ArrayList<>();
        for (String id : store.getStringSet(IDS, Collections.emptySet())) {
            String raw = store.getString("meta_" + id, null);
            if (raw == null) continue;
            try {
                JSONObject row = new JSONObject(raw);
                String patient = row.optString("patientName", "").toLowerCase(java.util.Locale.ROOT);
                String title = row.optString("title", "").toLowerCase(java.util.Locale.ROOT);
                String module = row.optString("module", "").toLowerCase(java.util.Locale.ROOT);
                if (q.isEmpty() || patient.contains(q) || title.contains(q) || module.contains(q)) rows.add(row);
            } catch (JSONException e) {
                Log.w(TAG, "Skipping invalid local record metadata " + id, e);
            }
        }
        rows.sort((a, b) -> Long.compare(b.optLong("updatedAt"), a.optLong("updatedAt")));
        JSONArray result = new JSONArray();
        for (JSONObject row : rows) result.put(row);
        return result;
    }

    public static synchronized JSONObject load(Context context, String id) throws Exception {
        if (id == null || !id.matches("[0-9a-fA-F-]{36}")) return null;
        byte[] plain = readEncrypted(context, id);
        return new JSONObject(new String(plain, java.nio.charset.StandardCharsets.UTF_8));
    }

    public static synchronized boolean delete(Context context, String id) throws Exception {
        if (id == null || !id.matches("[0-9a-fA-F-]{36}")) return false;
        SharedPreferences store = prefs(context);
        Set<String> ids = new HashSet<>(store.getStringSet(IDS, Collections.emptySet()));
        ids.remove(id);
        boolean ok = store.edit().remove("meta_" + id).putStringSet(IDS, ids).commit();
        if (ok) {
            File file = recordFile(context, id);
            if (file.exists()) file.delete();
        }
        return ok;
    }

    public static synchronized boolean deleteAll(Context context) throws Exception {
        SharedPreferences store = prefs(context);
        boolean ok = store.edit().clear().commit();
        if (ok) {
            File directory = new File(context.getFilesDir(), DIRECTORY);
            File[] files = directory.listFiles();
            if (files != null) for (File file : files) file.delete();
            if (directory.exists()) directory.delete();
        }
        return ok;
    }

    public static synchronized int count(Context context) throws Exception {
        return prefs(context).getStringSet(IDS, Collections.emptySet()).size();
    }
}
