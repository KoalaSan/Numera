# Suite settings reference / Referencia de Ajustes

Numera is the first reference implementation; other apps should reuse the visual contract rather than copying calculator-specific features. Existing package identities, preferences, signing and updater logic are unchanged.

## Information hierarchy / Jerarquía
1. Header: actual app icon, app name, installed build version, one-line purpose. App identity is separate from original project credits.
2. Appearance: theme, light/dark/dynamic colors, language; only implemented controls.
3. App preferences: each app's real options, switches with state, internal detail screens. Numera: starting screen, formatting, calculator, converter, vibration, keep-screen-on.
4. GitHub updates: honest informational row describing the existing foreground check, manual action, release notes. Do not label a setting as toggle if it is not configurable.
5. Diagnostics and privacy: optional local reports with explicit preview/confirmation, privacy policy, backup/restore if supported, clear cache if applicable.
6. About and licenses: own maintainer identity and version, legal notices, source repository, credits and original licenses.

## Material 3 tokens
- Use the existing Material 3 theme and its semantic colors. `primaryContainer/onPrimaryContainer` header; `secondaryContainer/onSecondaryContainer` icon badges; `surfaceBright` grouped rows; `surfaceContainer` background; primary section title; `onSurface` text and `onSurfaceVariant` secondary text.
- The default app palette remains the existing green/purple; user-selected light/dark, AMOLED and dynamic colors are never overridden.
- 16dp page gutters, 16dp between sections, 24dp card radius, 2dp row separation, 12dp icon/text gap. 40dp leading badges, 24dp icons, 72dp minimum row height, not fixed height. Header 56dp icon, 24dp radius.
- Typography: headlineSmall for identity, titleSmall headings (accessibility heading), bodyLarge title, bodyMedium subtitle. Text wraps, no fixed lines or clipping. 48dp minimum interactive target via whole-row interaction.
- In-app navigation gets a right chevron; direct actions (including links, update check and report) do not. Switch rows use one accessible toggle and display real persisted state. Decorative icons are not announced twice.
- Compose implementations: `core/ui/.../SuiteSettings.kt`; app routes retain existing callbacks. The current Android app icon is loaded from PackageManager, avoiding a stale upstream icon. Non-Android fallback is a calculator symbol.

## About, attribution and privacy
Numera is identified as independently adapted and maintained by Nicolás Rivas (@KoalaSan). Original project Unitto, Elshan Agaev and contributors, GPL-3.0 source and third-party notices remain available. No original authorship is reassigned. The own GitHub source, release, report, privacy and terms links are retained; the original author and upstream project links are clearly identified in Credits. The inherited rate service and its upstream privacy reference remain documented.

## Validation
The Android emulator test opens Settings through the real navigation drawer, visits and returns from existing preference destinations, toggles and verifies stored preferences, verifies native report dialog, checks About identity/credits/licenses, and captures light, dark and dynamic theme states. CI also repeats at 130% system font scale. No GitHub reports are submitted. Debug auto-update is disabled by the existing policy; release-download and installation validation belongs to the signed release workflow, not this UI change.
