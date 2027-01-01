# Auditoría de paridad: Vercel → Android

Fecha de auditoría: 2027-01-01

## Fuentes de referencia

- Versión web de referencia: `yomismtz/Yom_Dental_Analisis_Dentales_VERCEL`.
- Rama desplegada en Vercel: `feature/hero-dentista-paleta-original`.
- Commit desplegado: `90d893db2b3f41bfb0ce3aea0cfaa512cbb743d7` — “Add missing bird dentist characters to preview”.
- Despliegue de producción consultado: estado `READY`, proyecto `yom-dental-analisis-dentales`.
- Copia móvil: `yomismtz/YomDental_analisis_dentales_Version_mobil`.
- Rama de trabajo móvil: `integration/web-parity-audit`.
- Commit móvil auditado: `6bf349c80bff6e080558833029a82046451e6362`.

La versión web es la referencia funcional. La aplicación Android debe conservar su identidad móvil, funcionar en pantallas estrechas y mantener el identificador de paquete existente `yom.Analisis`. No se modificó el repositorio web ni su despliegue de producción durante esta auditoría.

## Comparación funcional

| Área | Versión web de referencia | Estado móvil observado | Paridad |
|---|---|---|---|
| Inicio y navegación | SPA con seis módulos principales: cefalometría, fotografía, panorámica, modelos, edad e integración | Inicio nativo con accesos directos a análisis angulares y evaluaciones radiográficas | Parcial |
| Aves y paletas | 30 paletas, ilustraciones, sonidos y personajes dentistas asociados | Catálogo nativo de aves/paletas/sonidos más pantalla web con personajes dentistas | Acceso a ambas experiencias; selección de paleta aún no sincronizada entre capas |
| Cefalometría | Módulo React de trazado, puntos, medidas y calibración | Trazado nativo Steiner y otros catálogos cefalométricos | Parcial: requiere cotejo de puntos, fórmulas, resultados y exportación |
| Análisis fotográfico | Nueve modalidades fotográficas con puntos, criterios visuales y reportes | Disponible dentro de la pantalla WebView que carga la aplicación web de Vercel | Acceso funcional online; no es módulo nativo ni offline |
| Panorámica | Revisión sistemática y Levandoski | Módulos completos accesibles por WebView; Levandoski y revisión nativa se conservan | Acceso web online; cotejo nativo pendiente |
| Modelos dentales | Little, Moyers, Tanaka-Johnston, Carey y relaciones intermaxilares | Disponible dentro de la pantalla WebView de Vercel | Acceso funcional online; no es módulo nativo ni offline |
| Edad y maduración | Módulo de edad con Nolla, Demirjian, CVM, Greulich y Pyle y Fishman | Módulo web completo accesible por WebView; Nolla y CVM nativos se conservan | Acceso web online; integración de resultados nativos pendiente |
| Informe integrado | Integra análisis disponibles y genera expediente académico | Exportaciones por estudio; no se encontró un flujo integrado equivalente | Pendiente |
| Estudios guardados | Exportación y gestión de resultados del cliente web | Lista local de estudios guardados y persistencia en el dispositivo | Parcial: falta unificar formatos y módulos |
| Trabajo sin conexión | El cliente web tiene recursos locales y pruebas de caché/offline | Recursos Android empaquetados y catálogos de aves offline | Parcial: falta validar todos los módulos y flujos sin red |

## Integración añadida en Android\n\nSe agregó `WebModulesActivity`, una pantalla Android que carga la aplicación web de referencia `https://yom-dental-analisis-dentales.vercel.app/` dentro de un WebView. Se agregó un acceso desde las pantallas de inicio de teléfono y tableta, sin quitar los módulos nativos. La pantalla admite JavaScript y almacenamiento DOM, selección de archivos para las entradas de imagen y descarga de informes PDF/archivos Blob a Descargas/YomDental. Los enlaces externos se abren fuera de la aplicación.\n\nEsta integración proporciona acceso a fotografía, modelos, expediente integrado, panorámica, edad y personajes dentistas de la web, pero requiere conexión a internet y no convierte esos módulos en código nativo ni los hace disponibles offline. Los estudios nativos y los estudios de la web todavía no comparten una base de datos.\n\n## Hallazgos técnicos

1. El cliente Android actual es una aplicación nativa Java. No es todavía una copia empaquetada del cliente React/Vite que está desplegado en Vercel.
2. La pantalla de inicio móvil expone Steiner, postura cráneo-cervical, vía aérea, Tweed, Powell, CVM, Levandoski, Nolla, reabsorción y revisión panorámica. Estos accesos no equivalen por sí solos a los seis módulos de la web.
3. El catálogo móvil de aves declara soporte offline para 30 paletas con ilustración, logotipo y sonido.
4. El cliente web asocia las paletas con ilustraciones de personajes dentistas. La pantalla nativa móvil observada muestra ave y logotipo, pero no una experiencia equivalente de personaje.
5. El identificador Android configurado es `yom.Analisis`. Debe preservarse para no convertir la adaptación en una aplicación distinta en Google Play. La app declara `INTERNET` y carga el sitio de referencia en WebView; por ello la política de privacidad y las declaraciones de Play Console ya no pueden afirmar que no existe conectividad o que todos los datos permanecen siempre en el dispositivo.
6. El flujo Android actual genera una fuente de liberación versionada antes de compilar. La versión base de Gradle no refleja por sí sola la versión final generada por CI; el manifiesto de compilación y el artefacto son la referencia de esa ejecución.

## Compilación Android de la integración WebView

- La compilación previa `53094661437` corresponde al commit base `6bf349c80bff6e080558833029a82046451e6362`; no contiene la integración WebView y no debe entregarse como APK de esta versión.
- La primera compilación con WebView (`53096848435`, commit `e33b99a...`) falló en `MainActivity.java` por dos secuencias `\\n` literales insertadas en el código Java.
- Se corrigieron ambas líneas en `MainActivity.java` y se actualizó la documentación, privacidad y términos para describir correctamente la integración híbrida.
- La compilación de la versión corregida debe verificarse mediante el workflow más reciente de la rama `integration/web-parity-audit`. No se declara APK disponible hasta que pruebas unitarias, lint, build APK, verificación de arranque en emulador y carga del artefacto terminen correctamente.
- Los APK de prueba de CI no son APK firmados para distribución en Google Play.

## Orden de trabajo recomendado

1. Mantener intacto el repositorio web y trabajar solo en ramas del repositorio móvil.
2. Definir una estrategia de integración que reutilice el cliente web como fuente funcional sin cambiar el identificador Android `yom.Analisis` ni perder los flujos nativos que aún no tengan equivalente web.
3. Completar y validar la experiencia móvil de fotografía, modelos e informe integrado.
4. Alinear los formularios de panorámica y edad con las funciones de la web.
5. Unificar el catálogo de aves, personajes dentistas, paletas y sonidos.
6. Validar orientación vertical/horizontal, pantallas estrechas, selección de imágenes/cámara, persistencia local, exportaciones y funcionamiento offline.
7. Generar un APK de prueba y verificar su instalación/arranque antes de considerar una compilación de distribución.

## Límite de esta auditoría

Esta auditoría identifica diferencias de alcance y no declara paridad completa. No se modificó la rama de producción web, no se publicó un nuevo despliegue de Vercel y no se cambió el identificador de paquete Android.
