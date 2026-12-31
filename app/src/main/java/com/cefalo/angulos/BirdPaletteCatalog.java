package com.cefalo.angulos;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Complete offline catalogue for the 30 bird palettes, icons, logos and calls. */
public final class BirdPaletteCatalog {
    private static final String PREFS = "yomceph_prefs";
    private static final String KEY_SELECTED = "selected_bird_palette";
    private static final String ASSET_FILE = "bird_palettes.json";
    private static List<Palette> cached;

    public static final class Palette {
        public final String id;
        public final String name;
        public final int birdDrawable;
        public final int logoDrawable;
        public final int soundResource;
        public final String[] swatches;
        public final Map<String, String> colors;

        private Palette(Context context, JSONObject json) {
            id = json.optString("id");
            name = json.optString("name");
            birdDrawable = resource(context, json.optString("birdResource"), "drawable");
            logoDrawable = resource(context, json.optString("logoResource"), "drawable");
            soundResource = resource(context, json.optString("soundResource"), "raw");
            JSONArray values = json.optJSONArray("swatches");
            swatches = new String[values == null ? 0 : values.length()];
            for (int i = 0; i < swatches.length; i++) swatches[i] = values.optString(i);
            JSONObject colorJson = json.optJSONObject("colors");
            Map<String, String> parsed = new LinkedHashMap<>();
            if (colorJson != null) {
                JSONArray keys = colorJson.names();
                if (keys != null) for (int i = 0; i < keys.length(); i++) {
                    String key = keys.optString(i);
                    parsed.put(key, colorJson.optString(key));
                }
            }
            colors = Collections.unmodifiableMap(parsed);
        }

        public int color(String key, int fallback) {
            String value = colors.get(key);
            if (value == null) return fallback;
            try { return android.graphics.Color.parseColor(value); }
            catch (IllegalArgumentException ignored) { return fallback; }
        }
    }

    private BirdPaletteCatalog() {}

    private static int resource(Context context, String name, String type) {
        if (name == null || name.isEmpty()) return 0;
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    public static synchronized List<Palette> all(Context context) {
        if (cached != null) return cached;
        List<Palette> result = new ArrayList<>();
        try (InputStream input = context.getAssets().open(ASSET_FILE);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
            JSONObject root = new JSONObject(output.toString(StandardCharsets.UTF_8.name()));
            JSONArray items = root.optJSONArray("palettes");
            if (items != null) for (int i = 0; i < items.length(); i++) {
                Palette palette = new Palette(context, items.getJSONObject(i));
                if (palette.birdDrawable != 0 && palette.logoDrawable != 0
                        && palette.soundResource != 0) result.add(palette);
            }
        } catch (Exception ignored) {
            // An incomplete catalogue is never allowed to crash the launcher.
        }
        cached = Collections.unmodifiableList(result);
        return cached;
    }

    public static Palette find(Context context, String id) {
        for (Palette palette : all(context)) if (palette.id.equals(id)) return palette;
        List<Palette> palettes = all(context);
        return palettes.isEmpty() ? null : palettes.get(0);
    }

    public static Palette selected(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return find(context, prefs.getString(KEY_SELECTED, "agapornis"));
    }

    public static void select(Context context, Palette palette) {
        if (palette == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_SELECTED, palette.id).apply();
    }

    /** Plays the bundled call associated with the selected palette; no network is used. */
    public static boolean play(Context context, Palette palette) {
        if (palette == null || palette.soundResource == 0) return false;
        MediaPlayer player = MediaPlayer.create(context.getApplicationContext(), palette.soundResource);
        if (player == null) return false;
        player.setOnCompletionListener(MediaPlayer::release);
        player.setOnErrorListener((mediaPlayer, what, extra) -> {
            mediaPlayer.release();
            return true;
        });
        player.start();
        return true;
    }
}
