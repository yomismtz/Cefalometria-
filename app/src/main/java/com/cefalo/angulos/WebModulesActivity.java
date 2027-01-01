package com.cefalo.angulos;

import android.app.DownloadManager;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;

public class WebModulesActivity extends AppCompatActivity {
    private static final String WEB_URL = "https://yom-dental-analisis-dentales.vercel.app/";
    private static final int FILE_CHOOSER_REQUEST = 7104;
    private WebView webView;
    private ProgressBar progress;
    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        configureWebView();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) webView.goBack();
                else finish();
            }
        });
        if (savedInstanceState == null) {
            webView.loadUrl(WEB_URL);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF7FAF8);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(10), dp(8), dp(10), dp(8));
        toolbar.setBackgroundColor(0xFFFFFFFF);

        Button back = new Button(this);
        back.setText("‹  VOLVER");
        back.setOnClickListener(v -> finish());
        toolbar.addView(back, new LinearLayout.LayoutParams(0, dp(48), 1f));

        TextView title = new TextView(this);
        title.setText("YOM DENTAL · MÓDULOS COMPLETOS");
        title.setTextColor(0xFF25443F);
        title.setTextSize(12);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        toolbar.addView(title, new LinearLayout.LayoutParams(0, dp(48), 2f));

        Button refresh = new Button(this);
        refresh.setText("↻");
        refresh.setContentDescription("Actualizar módulos web");
        refresh.setOnClickListener(v -> webView.reload());
        toolbar.addView(refresh, new LinearLayout.LayoutParams(dp(54), dp(48)));

        root.addView(toolbar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64)));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(3)));

        webView = new WebView(this);
        root.addView(webView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);
        webView.addJavascriptInterface(new DownloadBridge(), "YomDentalAndroid");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                    FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try {
                    startActivityForResult(Intent.createChooser(intent, "Seleccionar archivo"), FILE_CHOOSER_REQUEST);
                } catch (android.content.ActivityNotFoundException error) {
                    fileCallback = null;
                    callback.onReceiveValue(null);
                    Toast.makeText(WebModulesActivity.this,
                            "No hay una aplicación disponible para seleccionar archivos.",
                            Toast.LENGTH_LONG).show();
                }
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return routeUrl(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return routeUrl(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                installBlobDownloadSupport();
            }
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                request.setMimeType(mimeType);
                String cookie = CookieManager.getInstance().getCookie(url);
                if (cookie != null && !cookie.isEmpty()) request.addRequestHeader("Cookie", cookie);
                request.setTitle("Descarga YomDental");
                request.setDescription("Guardando archivo de análisis");
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                        safeFilename(contentDisposition, mimeType));
                DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                manager.enqueue(request);
                Toast.makeText(this, "Descarga iniciada.", Toast.LENGTH_SHORT).show();
            } catch (Exception error) {
                Toast.makeText(this, "No se pudo iniciar la descarga.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean routeUrl(Uri uri) {
        String host = uri.getHost();
        if (host != null && (host.equals("yom-dental-analisis-dentales.vercel.app")
                || host.endsWith(".vercel.app") && host.startsWith("yom-dental-analisis-dentales"))) {
            return false;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) {
            Toast.makeText(this, "No se pudo abrir el enlace.", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private void installBlobDownloadSupport() {
        String script = "(function(){if(window.__yomBlobBridgeInstalled)return;window.__yomBlobBridgeInstalled=true;"
                + "document.addEventListener('click',function(e){var a=e.target&&e.target.closest?e.target.closest('a[download]'):null;"
                + "if(!a||!a.href||!a.href.startsWith('blob:'))return;e.preventDefault();var name=a.download||'reporte-yomdental.pdf';"
                + "fetch(a.href).then(function(r){return r.blob()}).then(function(blob){var reader=new FileReader();"
                + "reader.onloadend=function(){var data=String(reader.result).split(',')[1]||'';"
                + "window.YomDentalAndroid.saveFile(name,blob.type||'application/octet-stream',data);};reader.readAsDataURL(blob);})"
                + ".catch(function(){alert('No fue posible guardar el informe.');});},true);})();";
        webView.evaluateJavascript(script, null);
    }

    private String safeFilename(String disposition, String mimeType) {
        String name = "YomDental-" + System.currentTimeMillis();
        if (disposition != null && disposition.contains("filename=")) {
            name = disposition.substring(disposition.indexOf("filename=") + 9).replace("\"", "").trim();
        } else if (mimeType != null && mimeType.contains("pdf")) {
            name += ".pdf";
        } else {
            name += ".download";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private class DownloadBridge {
        @JavascriptInterface
        public void saveFile(String fileName, String mimeType, String base64) {
            runOnUiThread(() -> {
                try {
                    byte[] bytes;
                    bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
                    String safeName = fileName == null ? "reporte-yomdental.pdf"
                            : fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
                    String type = mimeType == null || mimeType.isEmpty()
                            ? "application/octet-stream" : mimeType;
                    Uri destination;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ContentValues values = new ContentValues();
                        values.put(MediaStore.MediaColumns.DISPLAY_NAME, safeName);
                        values.put(MediaStore.MediaColumns.MIME_TYPE, type);
                        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                                Environment.DIRECTORY_DOWNLOADS + "/YomDental");
                        destination = getContentResolver().insert(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                        if (destination == null) throw new IllegalStateException("No se pudo crear el archivo.");
                        try (OutputStream output = getContentResolver().openOutputStream(destination)) {
                            if (output == null) throw new IllegalStateException("No se pudo abrir el archivo.");
                            output.write(bytes);
                        }
                    } else {
                        java.io.File folder = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        if (folder == null) throw new IllegalStateException("Carpeta no disponible.");
                        if (!folder.exists() && !folder.mkdirs()) throw new IllegalStateException("No se pudo crear la carpeta.");
                        java.io.File file = new java.io.File(folder, safeName);
                        try (java.io.FileOutputStream output = new java.io.FileOutputStream(file)) {
                            output.write(bytes);
                        }
                    }
                    Toast.makeText(WebModulesActivity.this,
                            "Informe guardado en Descargas/YomDental.", Toast.LENGTH_LONG).show();
                } catch (Exception error) {
                    Toast.makeText(WebModulesActivity.this,
                            "No se pudo guardar el informe: " + error.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && fileCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(results);
            fileCallback = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (fileCallback != null) {
            fileCallback.onReceiveValue(null);
            fileCallback = null;
        }
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
