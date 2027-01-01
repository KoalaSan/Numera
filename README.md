# Numera

Calculadora y conversor Android con una identidad propia, basados en [Unitto](https://github.com/sadellie/unitto), © Elshan Agaev y colaboradores. Numera es una edición independiente bajo GPL-3.0; no está afiliada al desarrollador original.

## Funciones

- Calculadora, historial, conversión de unidades, cálculo de fechas, zonas horarias e índice de masa corporal, sobre la base de Unitto.
- Material Design 3 Expressive con paleta verde y morada, temas claro, oscuro y AMOLED; Material You opcional.
- Widgets y ajustes conservados de la base original.
- Comprobación de actualizaciones desde [GitHub Releases de Numera](https://github.com/KoalaSan/Numera/releases). El instalador verifica la identidad y firma del APK, y requiere confirmación del usuario.
- Acerca de → Reportar un problema: resumen técnico local opcional, vista previa y apertura voluntaria de un borrador de incidencia en GitHub. Nada se envía automáticamente.

## Estado y descargas

La versión de desarrollo inicial `0.1.0` ha compilado correctamente en [GitHub Actions](https://github.com/KoalaSan/Numera/actions/runs/53130075500). Su APK debug fue verificado por identidad de paquete y firma; no se ha probado en un teléfono físico ni publicado como APK estable. El APK de distribución estable aún no está publicado. La [compilación de prueba](https://github.com/KoalaSan/Numera/actions) valida el código y, si termina correctamente, genera un artefacto de depuración separado; no publica Releases automáticamente. La versión de prueba no es una actualización compatible de Unitto ni de otra aplicación existente.

## Desarrollo

- Código de origen: Unitto, commit `02791d63a0ad0d9866322889ae980a923e53fd82`.
- Identificador estable: `es.koalasan.numera`; prueba: `es.koalasan.numera.debug`.
- Construcción: Android SDK 36, toolchains Java 11/21 y wrapper Gradle 9.3.1.
- Compilación: `bash gradlew :androidApp:assembleDebug`.
- Integración: [docs/NUMERA_INTEGRATION.md](docs/NUMERA_INTEGRATION.md).
- Preparación de una release firmada, sin publicación automática: [docs/RELEASING.md](docs/RELEASING.md).
- [Arquitectura](ARCHITECTURE.md), [Contribuciones](CONTRIBUTING.md) y [Seguridad](SECURITY.md).
- [Política de privacidad](docs/PRIVACY.md), [licencia y atribución](docs/TERMS.md), [GPL-3.0](LICENSE).
- Documentación original y atribuciones: [proyecto Unitto](https://github.com/sadellie/unitto/tree/02791d63a0ad0d9866322889ae980a923e53fd82). Los archivos y avisos originales permanecen en el historial del fork.
