# Declaraciones de seguridad de datos — Google Play

**Aplicación:** YomDental · Análisis Dentales  
**Application ID:** `yom.Analisis`  
**Actualización:** 1 de enero de 2027

Este documento es una guía de revisión técnica, no una respuesta automática para Play Console. Las respuestas finales deben verificarse contra el APK/AAB exacto que se publique y contra las prácticas vigentes del sitio web integrado.

## Cambios relevantes de la versión híbrida

- La app declara permiso `INTERNET`.
- Incluye un WebView que carga `https://yom-dental-analisis-dentales.vercel.app/`.
- El WebView habilita JavaScript y almacenamiento DOM.
- El usuario puede seleccionar archivos desde el dispositivo para utilizarlos en módulos web.
- El WebView admite descargas de archivos e informes generados por el sitio.
- Los módulos nativos mantienen funciones de procesamiento y almacenamiento local.
- Los estudios nativos y web no están unificados automáticamente.

## Consecuencias para las declaraciones

No reutilizar respuestas anteriores que afirmaban que la aplicación no tenía permiso de internet o que ningún dato podía salir del dispositivo.

El servicio web recibe solicitudes de red para cargar páginas y recursos. Los datos introducidos o archivos seleccionados dentro del WebView pueden estar sujetos al procesamiento del sitio web y de su proveedor de alojamiento. Antes de declarar si se recopilan, comparten o transmiten datos personales, revisar el código desplegado, los registros y las políticas de los proveedores.

Las categorías potencialmente implicadas incluyen:
- fotos e imágenes (incluidas radiografías);
- información de salud o datos relacionados con análisis odontológicos;
- identificadores o datos introducidos en formularios;
- datos técnicos de conexión y uso del servicio web.

## Verificación obligatoria antes de publicar

1. Auditar la versión web desplegada y sus dependencias de terceros.
2. Confirmar si imágenes o datos de pacientes se procesan exclusivamente en el cliente o se envían a servicios remotos.
3. Revisar registros y retención del proveedor de alojamiento.
4. Verificar permisos y comportamiento del WebView en el APK/AAB final.
5. Completar Data Safety y las declaraciones de salud con base en evidencia de la versión exacta.
6. Publicar una política de privacidad accesible y coherente con las prácticas reales.

**No declarar “no se recopilan ni comparten datos” sin una auditoría que lo confirme.**
