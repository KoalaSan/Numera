# Seguridad — Numera

Reporta problemas de funcionamiento desde Acerca de → Reportar un problema, o [Issues](https://github.com/KoalaSan/Numera/issues/new). No publiques contraseñas, archivos, cálculos, notas, identificadores o volcados de diagnóstico sin revisar. Las vulnerabilidades con impacto de seguridad y datos sensibles deben comunicarse de forma privada al propietario; no incluyas una prueba que exponga secretos en una incidencia pública.

## Permisos Android

Los permisos fueron verificados en el APK de prueba de Numera 0.1.0 (Android SDK 36):

- `VIBRATE`: respuesta háptica.
- `INTERNET`: tipos de cambio y metadatos/descarga de actualizaciones desde GitHub.
- `REQUEST_INSTALL_PACKAGES`: instalar una actualización verificada únicamente tras confirmación del usuario y autorización del sistema.
- `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`: funcionalidad heredada y dependencias relacionadas con widgets/red.
- Permiso interno `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` dependiente del identificador de instalación: receptor dinámico no exportado.

## Red y privacidad

La conversión de divisas usa por defecto [Free Currency Exchange Rates API](https://github.com/fawazahmed0/exchange-api), servida por `cdn.jsdelivr.net`. Se puede elegir un proveedor alternativo compatible desde las opciones avanzadas de conversión. Los scripts de ejemplo se conservan en [alternative](alternative/). Para detalles de privacidad y diagnósticos locales, consulte [Privacidad](docs/PRIVACY.md).

El actualizador integrado consulta únicamente Releases de `KoalaSan/Numera`. Comprueba paquete, versión, certificado y SHA-256 antes de solicitar la instalación mediante Android. No instala automáticamente. El FileProvider sólo expone la cache de actualizaciones y no se exporta. Los informes técnicos son voluntarios; no se envían automáticamente, se puede borrar el diagnóstico local y se previsualiza antes de abrir una incidencia pública.

La firma de distribución exige una clave persistente privada y exclusiva de Numera. Consulte [Preparar release](docs/RELEASING.md); nunca almacene ni comparta claves o contraseñas en este repositorio.
