# Preparar una versión estable de Numera

Cada versión distribuida conserva el identificador `es.koalasan.numera` y la misma identidad de firma. La app de prueba usa `es.koalasan.numera.debug` y no se actualiza con una versión estable. No use una clave de depuración ni la de otra aplicación para firmar las versiones estables.

## Configuración de confianza (una vez, por el propietario)

Configure el entorno de GitHub Actions `numera-release` con revisores obligatorios y sin acceso a las ramas no autorizadas. Mantenga la clave de firma de Numera y su copia de seguridad cifrada fuera del repositorio. Configure estas variables secretas **del entorno** (no en el código):

| Secreto | Valor esperado |
|---|---|
| `NUMERA_KEYSTORE_BASE64` | Almacén de claves persistente de Numera, codificado en base64. |
| `NUMERA_STORE_PASSWORD` | Contraseña del almacén de claves. |
| `NUMERA_KEY_ALIAS` | Alias de la clave de Numera. |
| `NUMERA_KEY_PASSWORD` | Contraseña de la clave. |

Configure también la **variable** `NUMERA_CERT_SHA256` con la huella SHA-256 previamente comprobada del certificado autorizado. La huella no es una clave privada. No reutilice claves entre aplicaciones. El flujo no genera ni cambia una identidad de firma si falta configuración; falla sin publicar nada. No pegue secretos en incidencias, mensajes o commits.

## Flujo de preparación

1. Actualice `versionCode` (siempre creciente) y `versionName` en `gradle/libs.versions.toml`. Revise cambios, pruebas y compilación debug. La acción **Validate unsigned Numera production build** comprueba la compilación minificada, el paquete final, la ausencia de modo debug y el ascenso de ambos campos de versión respecto de las Releases estables anteriores. Su APK sin firma es sólo un intermedio; no se instala ni publica.
2. La comprobación de versiones consulta exclusivamente las releases públicas de Numera y sus archivos `update.json`. Si una release previa carece de metadata válida, el flujo falla de forma segura para evitar una versión que no pueda actualizarse. En la acción **Prepare signed Numera release candidate**, seleccione manualmente `master`. Su ejecución es explícita; no comienza por un push o por una etiqueta. El trabajo requiere el entorno `numera-release`.
3. Se compila el APK release sin firma, se alinea para páginas de 16 KiB, se firma con la clave autorizada y `scripts/make_update.py` verifica paquete, versión estable, firma y SHA-256 del archivo. Si hay una discrepancia no se produce artefacto.
4. El artefacto contiene exclusivamente `Numera-<versión>.apk` y `update.json`. Revise ambos y pruebe una instalación y actualización real sobre una versión anterior firmada con la misma identidad. Una comprobación de firma en CI no sustituye esa prueba.
5. Sólo después de aprobarlos, publique manualmente esos dos archivos en una Release **estable** del repositorio Numera etiquetada `v<versión>`. El nombre del APK debe conservarse, porque lo referencia `update.json`. La acción no publica releases, no tiene permisos de escritura y no distribuye la clave privada.

Si pierde la clave, no se puede actualizar normalmente una instalación firmada con la identidad anterior. No plantee una actualización incompatible como si conservara los datos. Mantenga una copia segura antes de publicar la primera versión.
