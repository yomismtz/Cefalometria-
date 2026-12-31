package com.cefalo.angulos;

import android.content.Context;
import android.media.MediaPlayer;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Offline catalogue for the bird characters. Images and MP3 files are packaged
 * in drawable-nodpi and raw, so selection and playback never require a network.
 */
public final class BirdAssetCatalog {
    public static final class Bird {
        public final String id;
        public final String label;
        public final String drawableName;
        public final String soundName;

        private Bird(String id, String label, String drawableName, String soundName) {
            this.id = id;
            this.label = label;
            this.drawableName = drawableName;
            this.soundName = soundName;
        }
    }

    private static final Map<String, Bird> BIRDS;
    static {
        Map<String, Bird> birds = new LinkedHashMap<>();
        add(birds, "agaporni", "Agapornis", "agapornis_colorido_en_rama", "agaporni");
        add(birds, "buho", "Búho real", "buho_real_sobre_rama_con_hojas", "buho_real");
        add(birds, "ninfa", "Cacatúa ninfa", "cacatua_ninfa_adorable_en_perfil", "ninfa");
        add(birds, "colibri", "Colibrí", "colibri_turquesa_sobre_rama_y_hojas", "colibri");
        add(birds, "cuervo", "Cuervo", "cuervo_caricaturesco_en_rama", "cuervo");
        add(birds, "faisan", "Faisán", "faisan_colorido_de_estilo_caricaturesco", "faisan");
        add(birds, "gallo", "Gallo", "gallo_caricaturesco_multicolor_con_cola_majestuosa", "gallo");
        add(birds, "guacamaya", "Guacamaya roja", "guacamaya_roja_colorida_en_vuelo", "guacamaya_roja");
        add(birds, "guacamayo", "Guacamayo azul y amarillo", "guacamayo_azul_y_amarillo_caricaturesco", "guacamayo_azul");
        add(birds, "pavo", "Pavo real", "pavo_caricaturesco_con_cola_vibrante", "pavo_real");
        add(birds, "quetzal", "Quetzal", "quetzal_adorable_de_plumas_esmeralda", "quetzal");
        add(birds, "tucan", "Tucán", "tucan_colorido_de_estilo_mascotin", "tucan");
        BIRDS = Collections.unmodifiableMap(birds);
    }

    private BirdAssetCatalog() {}

    private static void add(Map<String, Bird> target, String id, String label,
                            String drawableName, String soundName) {
        target.put(id, new Bird(id, label, drawableName, soundName));
    }

    public static Map<String, Bird> all() { return BIRDS; }
    public static Bird get(String id) { return BIRDS.get(id); }

    public static int drawableId(Context context, String id) {
        Bird bird = get(id);
        return bird == null ? 0 : context.getResources().getIdentifier(
                bird.drawableName, "drawable", context.getPackageName());
    }

    public static int soundId(Context context, String id) {
        Bird bird = get(id);
        return bird == null ? 0 : context.getResources().getIdentifier(
                bird.soundName, "raw", context.getPackageName());
    }

    /** Plays the bundled bird sound. The player releases its decoder on completion. */
    public static boolean play(Context context, String id) {
        int resourceId = soundId(context, id);
        if (resourceId == 0) return false;
        MediaPlayer player = MediaPlayer.create(context.getApplicationContext(), resourceId);
        if (player == null) return false;
        player.setOnCompletionListener(MediaPlayer::release);
        player.setOnErrorListener((mp, what, extra) -> {
            mp.release();
            return true;
        });
        player.start();
        return true;
    }
}
