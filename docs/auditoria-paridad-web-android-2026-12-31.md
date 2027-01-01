# Auditoría de paridad web → Android
Fecha: 2026-12-31

## Repositorios revisados
- Referencia web: https://github.com/yomismtz/Yom_Dental_Analisis_Dentales_VERCEL
- Android: https://github.com/yomismtz/YomDental_analisis_dentales_Version_mobil

## Resultado ejecutivo
La aplicación Android es un proyecto nativo Java independiente. La aplicación de referencia contiene un backend Python (módulos bajo app/) y un cliente web JavaScript. No es seguro ni técnicamente correcto copiar módulos Python directamente a Android; requieren una portabilidad funcional a Java o un backend/API compatible.

## Funcionalidad ya presente en Android
- Análisis cefalométrico angular y lineal con catálogos propios.
- Mediciones de perfil facial, postura cráneo-cervical y triángulo dentofacial.
- Captura y marcado de puntos anatómicos sobre radiografías.
- Evaluación radiográfica/panorámica estructurada.
- Estudios guardados y flujos de exportación implementados.
- Guías anatómicas, recursos gráficos de aves y sonidos.
- Pruebas unitarias para validación, referencias cefalométricas, carpal/Fishman y lógica radiográfica.
- Páginas de privacidad y términos en docs/, con listas de publicación y seguridad para Play Console.

## Funcionalidad web que requiere verificación/portabilidad antes de declararla integrada
La versión web incluye módulos Python para edad, análisis cefalométrico, altura incisiva, Little, Levandoski, Moyers, Nolla, análisis panorámico, fotografía/perfil, base de datos y exportación de reportes. La presencia de archivos Android con nombres parecidos no acredita equivalencia de algoritmo, referencias, interpretación o resultados.
Se requiere una matriz por módulo con entradas, fórmulas, normas clínicas, salidas, persistencia, pruebas de regresión y correspondencia de UI.

## Compilación y publicación
- Android configura Java 17, Gradle 8.13 en GitHub Actions, Android SDK 36, pruebas unitarias, lint, build APK y verificación de arranque en emulador.
- El workflow de Play genera un AAB firmado solamente cuando existen los secretos de firma requeridos.
- El workflow `prepare-release-source.py` modifica/genera archivos antes de compilar y verifica una versión de lanzamiento concreta. La versión actual de `main` declara versionCode 24/versionName 1.23, mientras el generador espera v1.34/code 35. Es una discrepancia importante: el workflow probablemente no superaría la verificación al ejecutarse desde ese snapshot sin la generación y los scripts alineados.
- No se ejecutó Gradle ni Android Emulator desde esta auditoría, por lo que no se declara un APK/AAB nuevo como compilado o verificado.

## Recomendación de integración
1. Mantener la app Android nativa como producto Play Store.
2. Crear pruebas de referencia compartidas entre web y Android para cada algoritmo.
3. Portar en orden los módulos ausentes o divergentes, empezando por los cálculos cefalométricos y luego análisis de modelos/panorámica/fotografía.
4. Ejecutar tests, lint, build debug, arranque en emulador y build AAB firmado.
5. Revisar normas clínicas con bibliografía/criterios acordados; no copiar umbrales automáticamente si difieren entre plataformas.
6. Integrar a main solo mediante PR revisado.

## Estado
Esta rama contiene únicamente este informe de auditoría. No modifica main, la rama de Vercel, código funcional ni credenciales de firma.
