package com.cefalo.angulos;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Bundled color palettes. Selection is persisted locally and works offline. */
public final class OfflinePaletteCatalog {
    public static final String PREFS = "yomceph_prefs";
    public static final String KEY_PALETTE = "selected_palette";

    public static final class Palette {
        public final String id;
        public final String label;
        public final int primary;
        public final int secondary;
        public final int accent;
        public final int background;
        public final int surface;
        public final int surfaceAlt;
        public final int text;
        public final int muted;

        private Palette(String id, String label, int primary, int secondary, int accent,
                        int background, int surface, int surfaceAlt, int text, int muted) {
            this.id = id; this.label = label; this.primary = primary;
            this.secondary = secondary; this.accent = accent;
            this.background = background; this.surface = surface;
            this.surfaceAlt = surfaceAlt; this.text = text; this.muted = muted;
        }
    }

    private static final List<Palette> PALETTES = Collections.unmodifiableList(Arrays.asList(
        // Exact eight-color palette from the desktop/web theme.py.
        new Palette("botanica", "Botánica",
            0xFF356B72, 0xFF8CA7A2, 0xFFD99A72, 0xFFF3F4F1,
            0xFFFFFFFF, 0xFFE7ECE9, 0xFF273B43, 0xFF788A87),
        // Existing Android identity palette, retained as an alternative.
        new Palette("lila_menta", "Lila y menta",
            0xFF5B3FA4, 0xFF2C7E86, 0xFFE1B7F2, 0xFFF4EEFF,
            0xFFFFFFFF, 0xFFDCF8F1, 0xFF3D3946, 0xFF6A6471),
        // High-contrast dark palette for low-light use.
        new Palette("noche", "Noche",
            0xFFBDA5F2, 0xFF75C9C0, 0xFFF0B58F, 0xFF17151D,
            0xFF24212C, 0xFF302B39, 0xFFF5F1FA, 0xFFC3BBCD)
    ));

    private OfflinePaletteCatalog() {}

    public static List<Palette> all() { return PALETTES; }

    public static Palette get(String id) {
        for (Palette palette : PALETTES) if (palette.id.equals(id)) return palette;
        return PALETTES.get(0);
    }

    public static Palette selected(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return get(prefs.getString(KEY_PALETTE, "botanica"));
    }

    public static void select(Context context, String id) {
        get(id); // Validate/fallback against the bundled catalogue.
        boolean valid = false;
        for (Palette palette : PALETTES) if (palette.id.equals(id)) valid = true;
        if (!valid) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_PALETTE, id).apply();
    }
}
