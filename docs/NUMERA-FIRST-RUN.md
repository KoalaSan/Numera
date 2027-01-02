# Bienvenida de Numera

- Aparece únicamente en la primera instalación, una vez que las preferencias están cargadas. Las instalaciones actualizadas desde una versión anterior no reciben un asistente forzado; tampoco se interrumpen los accesos directos que abren una herramienta concreta.
- Permite elegir calculadora o conversor como pantalla inicial, grados o radianes y vibración. Se mantienen los ajustes existentes si se omite; no se piden permisos ni cuenta. Las opciones se pueden cambiar desde Ajustes o la calculadora.
- Material 3 y tema vigente de Numera, scroll para pantallas pequeñas y textos en español e inglés.
- Ajustes incluye acceso directo al actualizador integrado; se conserva Acerca de. La comprobación automática de actualizaciones espera a que se cierre la bienvenida. Comprueba en cada arranque en frío o entrada al primer plano; limita peticiones dentro del proceso a 30 segundos, o 90 si hubo error. «Más tarde» aplaza esa versión durante 6 horas, no bloquea otra versión ni una comprobación manual. El paquete debug no inicia comprobaciones automáticas contra el canal de producción.
- Sin cambios de versión, package ID, firma, permisos o canales de publicación.

## Prueba

`bash gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug --no-daemon`

En un dispositivo/emulador limpio (API 35), usar el APK de depuración y ejecutar `bash gradlew :androidApp:connectedDebugAndroidTest --no-daemon`. Las pruebas de interfaz seleccionan opciones, comprueban persistencia tras recrear, y comprueban que omitir no aplica las selecciones. La política de arranque se prueba también sin dispositivo, incluyendo actualización in situ, metadatos ausentes y deep links. Cinco pruebas adicionales comprueban apertura de proceso nuevo, intervalos, error, snooze de versión y comprobación manual. La oferta e instalación de un nuevo APK de producción compatible requiere aún una prueba de actualización sobre la firma persistente; no se afirma aquí que se haya realizado.
