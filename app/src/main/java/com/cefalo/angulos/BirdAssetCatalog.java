package com.cefalo.angulos;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Backward-compatible access to the full 30-bird offline palette catalogue. */
public final class BirdAssetCatalog {
    public static final class Bird {
        public final String id;
        public final String label;
        public final int drawableId;
        public final int soundId;

        private Bird(BirdPaletteCatalog.Palette palette) {
            id = palette.id;
            label = palette.name;
            drawableId = palette.birdDrawable;
            soundId = palette.soundResource;
        }
    }

    private BirdAssetCatalog() {}

    public static Map<String, Bird> all(Context context) {
        Map<String, Bird> result = new LinkedHashMap<>();
        for (BirdPaletteCatalog.Palette palette : BirdPaletteCatalog.all(context)) {
            result.put(palette.id, new Bird(palette));
        }
        return Collections.unmodifiableMap(result);
    }

    public static Bird get(Context context, String id) {
        BirdPaletteCatalog.Palette palette = BirdPaletteCatalog.find(context, id);
        return palette == null ? null : new Bird(palette);
    }

    public static int drawableId(Context context, String id) {
        Bird bird = get(context, id);
        return bird == null ? 0 : bird.drawableId;
    }

    public static int soundId(Context context, String id) {
        Bird bird = get(context, id);
        return bird == null ? 0 : bird.soundId;
    }

    public static boolean play(Context context, String id) {
        return BirdPaletteCatalog.play(context, BirdPaletteCatalog.find(context, id));
    }
}
