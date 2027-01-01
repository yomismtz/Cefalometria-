# YomDental · Análisis Dentales

Aplicación Android para análisis y formación odontológica. Esta rama integra los módulos nativos existentes con acceso WebView a la versión web completa.

## Aplicación Android

- **Nombre:** YomDental · Análisis Dentales
- **Application ID:** `yom.Analisis` (se conserva para mantener la identidad de la aplicación publicada).
- **Plataforma:** Android.
- **Módulos nativos:** análisis cefalométricos y evaluaciones radiográficas disponibles en la aplicación.
- **Módulos web:** fotografía, panorámica, modelos dentales, edad/maduración e informe integrado, mediante conexión a la versión web de referencia.
- **Catálogo visual:** selección de aves, paletas y sonidos disponibles en el cliente nativo; la experiencia web mantiene su propio estado de paleta.

## Versión web de referencia

La versión web oficial que sirve como referencia funcional es:

https://yom-dental-analisis-dentales.vercel.app/

El acceso desde Android se realiza mediante una pantalla WebView. Por tanto, esos módulos requieren conexión a internet. Esta integración no significa que todos los módulos web estén reescritos como código nativo ni que funcionen sin conexión.

Repositorio web de referencia: https://github.com/yomismtz/Yom_Dental_Analisis_Dentales_VERCEL

## Compilación

La compilación de prueba se ejecuta mediante GitHub Actions con el workflow **Build YomDental Análisis Dentales APK and Bundle**. Un APK solo se considera disponible cuando la ejecución correspondiente termina correctamente y el artefacto se verifica.

## Privacidad y condiciones

- [Política de privacidad](PRIVACY_POLICY.md)
- [Términos y condiciones](TERMS_OF_USE.md)
- [Auditoría de paridad web/Android](WEB_PARITY_AUDIT.md)
- [Ficha de Google Play](STORE_LISTING_ES.md)

**Importante:** la pantalla WebView conecta con un servicio web externo. Las solicitudes de red y los archivos que el usuario decida abrir o enviar a través de los módulos web pueden quedar sujetos al funcionamiento y a las políticas de ese servicio. No debe describirse esta versión híbrida como una aplicación completamente offline ni como una aplicación que nunca transmite información.
