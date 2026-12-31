# Catálogo offline de 30 aves

Rama: `integration/web-parity-audit`

- El catálogo `app/src/main/assets/bird_palettes.json` contiene 30 entradas con identificadores únicos.
- Cada entrada referencia un recurso `palette_bird_*`, un recurso `palette_logo_*` y un sonido `palette_sound_*`.
- Los 30 iconos, 30 logotipos y 30 sonidos se validaron por nombre de recurso; no hay referencias ausentes.
- Los sonidos se distribuyen en 20 MP3 y 10 M4A. Android MediaPlayer puede reproducir ambos formatos soportados por el dispositivo.
- `BirdPaletteCatalog` carga el JSON desde assets locales, persiste la selección y reproduce el sonido local.
- `MainActivity` presenta el ave y logotipo elegidos y aplica los colores de la paleta a la pantalla principal.
- Se normalizaron los nombres heredados de recursos Android a minúsculas y guiones bajos para cumplir las reglas de AAPT.

Todos los recursos permanecen empaquetados localmente; esta función no necesita conexión de red.
