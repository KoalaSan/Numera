# Contribuir a Numera

Numera es una edición independiente de [Unitto](https://github.com/sadellie/unitto), conservando el historial y la licencia GPL-3.0. Las contribuciones a esta edición van exclusivamente aquí; respete las normas propias de cualquier proyecto upstream al contribuirle directamente.

- Consulte [Arquitectura](ARCHITECTURE.md) antes de modificar módulos.
- Abra una incidencia con pasos reproducibles y sin información personal; vea [Seguridad](SECURITY.md). Puede usar Ajustes → Acerca de → Reportar un problema.
- Trabaje en una rama propia y describa el cambio en una Pull Request a `master`. Respete el estilo existente y la atribución/licencia de cada archivo.
- Mantenga las traducciones, la accesibilidad, el cálculo y el almacenamiento local. No cambie `applicationId`, identificadores de rutas o formatos de respaldo sin migración validada.
- Ejecute `python3 -m unittest discover -s scripts/tests -v` y `bash gradlew :androidApp:assembleDebug`. Verifique en dispositivo las interacciones que cambie.
- El flujo debug no distribuye una versión estable. Para firma persistente y publicación, consulte [Releases](docs/RELEASING.md).
