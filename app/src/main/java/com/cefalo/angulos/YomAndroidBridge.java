package com.cefalo.angulos;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class YomAndroidBridge {
    private final AppCompatActivity activity;
    private final WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingMime = "application/octet-stream";
    private String pendingName = "YomDental-archivo";

    public YomAndroidBridge(AppCompatActivity activity, WebView webView) {
        this.activity = activity;
        this.webView = webView;
    }

    @JavascriptInterface
    public boolean isAndroid() { return true; }

    @JavascriptInterface
    public boolean isOfflineCapable() { return true; }

    @JavascriptInterface
    public String savePatientAnalysis(String json) {
        try {
            JSONObject input = new JSONObject(json);
            JSONObject saved = YomLocalStudyStore.save(activity, input);
            JSONObject response = new JSONObject();
            response.put("ok", true);
            response.put("record", saved);
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @JavascriptInterface
    public String listPatientAnalyses(String query) {
        try {
            JSONObject response = new JSONObject();
            response.put("ok", true);
            response.put("records", YomLocalStudyStore.list(activity, query));
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @JavascriptInterface
    public String loadPatientAnalysis(String id) {
        try {
            JSONObject row = YomLocalStudyStore.load(activity, id);
            JSONObject response = new JSONObject();
            response.put("ok", row != null);
            if (row != null) response.put("record", row);
            else response.put("message", "No se encontró el análisis.");
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @JavascriptInterface
    public String deletePatientAnalysis(String id) {
        try {
            JSONObject response = new JSONObject();
            response.put("ok", YomLocalStudyStore.delete(activity, id));
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @JavascriptInterface
    public String deleteAllPatientAnalyses() {
        try {
            JSONObject response = new JSONObject();
            response.put("ok", YomLocalStudyStore.deleteAll(activity));
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @JavascriptInterface
    public String saveExport(String filename, String mime, String base64) {
        try {
            byte[] bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
            String safeName = filename == null ? "YomDental-export" : filename.replaceAll("[^A-Za-z0-9._-]", "_");
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                values.put(MediaStore.Downloads.MIME_TYPE, mime);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Yom Dental");
                Uri uri = activity.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("No se pudo crear el archivo en Descargas.");
                try (OutputStream output = activity.getContentResolver().openOutputStream(uri)) {
                    if (output == null) throw new IllegalStateException("No se pudo abrir el archivo.");
                    output.write(bytes);
                }
            } else {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, safeName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                Uri uri = activity.getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
                if (uri == null) throw new IllegalStateException("No se pudo crear el archivo.");
                try (OutputStream output = activity.getContentResolver().openOutputStream(uri)) {
                    if (output == null) throw new IllegalStateException("No se pudo abrir el archivo.");
                    output.write(bytes);
                }
            }
            JSONObject response = new JSONObject();
            response.put("ok", true);
            return response.toString();
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    private String error(String message) {
        try {
            JSONObject response = new JSONObject();
            response.put("ok", false);
            response.put("message", message == null ? "Error nativo de Android." : message);
            return response.toString();
        } catch (Exception ignored) { return "{\"ok\":false}"; }
    }

    public WebChromeClient createChromeClient(ValueCallback<Uri[]> callback) {
        return new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> filePathCallback,
                    FileChooserParams fileChooserParams
            ) {
                if (callback != null) callback.onReceiveValue(null);
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = filePathCallback;
                Intent intent = fileChooserParams.createIntent();
                try {
                    activity.startActivityForResult(intent, 7301);
                    return true;
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
            }
        };
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != 7301 || fileCallback == null) return;
        Uri[] results = null;
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (data.getData() != null) results = new Uri[]{data.getData()};
            else if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                results = new Uri[count];
                for (int i=0;i<count;i++) results[i]=data.getClipData().getItemAt(i).getUri();
            }
        }
        fileCallback.onReceiveValue(results);
        fileCallback = null;
    }
}
