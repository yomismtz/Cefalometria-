# Yom Dental móvil

Este repositorio empaqueta el frontend React/Vite del repositorio
[yomismtz/Yom_Dental_Analisis_Dentales](https://github.com/yomismtz/Yom_Dental_Analisis_Dentales)
dentro de la aplicación Android existente.

## Compilación reproducible

El workflow `.github/workflows/yom-dental-mobile.yml`:

1. Descarga el código fuente web desde la rama `feature/avis-multiplatform-local`.
2. Ejecuta `npm ci` y `npm run build`.
3. Copia el resultado en `app/src/main/assets/yomdental`.
4. Compila `app:assembleDebug` con Java 17 y Gradle.
5. Publica el APK como artefacto de GitHub Actions.

La aplicación usa un WebView local; el uso normal no depende de alojar la interfaz web en un servidor. Las funcionalidades de análisis y exportación se ejecutan en el dispositivo.

## Datos

La app web de Yom Dental no debe incorporar expedientes, sincronización en la nube ni persistencia de análisis. Las imágenes y los resultados deben permanecer en memoria durante el trabajo del usuario y exportarse solo cuando el usuario lo solicite.

## APK

Después de ejecutar el workflow, descargar el artefacto `yom-dental-mobile-debug`
desde Actions. Es un APK de depuración, no una compilación firmada de producción.
