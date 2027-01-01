# Numera — Android adaptation

- Base: [Unitto](https://github.com/sadellie/unitto), exact revision `02791d63a0ad0d9866322889ae980a923e53fd82`.
- License: GPL-3.0. Upstream copyright and author credit retained.
- Release Android ID: `es.koalasan.numera`; development ID: `es.koalasan.numera.debug`. Keep signing keys private and stable. Existing Unitto and other apps remain independent; do not overwrite or migrate user data.
- Native app starts on existing calculator; existing converter, history, widgets and optional Material You and AMOLED modes remain.
- New default fixed semantic Material3 palette, custom icon and launcher label; localized About name, links and Check for updates.
- Update target: `KoalaSan/Numera` GitHub Releases. Releases must use matching package ID, signing certificate, strictly increasing versionCode and validated update manifest.
- Build Android: `./gradlew :androidApp:assembleDebug` or `:androidApp:assembleRelease` with signing provided externally. The source uses Android SDK 36, Gradle 9.3.1, and its existing toolchain requirements. No upstream signing credentials are used.

CI creates an unsigned-for-release, automatically debug-signed development APK as an Actions artifact only. The development package does not accept a stable release update. After a release APK has been signed by the authorized persistent certificate, generate metadata without publishing or modifying it:

```sh
python3 scripts/make_update.py Numera-0.1.0.apk \
  --aapt "$ANDROID_HOME/build-tools/36.0.0/aapt" \
  --apksigner "$ANDROID_HOME/build-tools/36.0.0/apksigner" \
  --expected-cert-sha256 '<authorized signer SHA-256>' \
  --output update.json
```

Publish the verified APK with `update.json` as assets on the matching stable release tag, e.g. `v0.1.0` (versionCode `1`). Increasing version codes, package identity and certificate continuity are required for later updates. No release-signing secrets are committed.

## Diagnostic reporting and CI repository correction

- About → Report a problem opens the shared optional diagnostic reporter. Its local exception handler stores bounded class and frame names only; crash details are optional and unchecked by default. Users preview the exact report before opening a GitHub issue draft. Nothing is silently submitted or uploaded.
- On 2027-01-01 CI job 164518969108 failed before Android compilation: Gradle could not resolve the Android application plugin 9.0.0. The official Google Maven marker POM and AGP POM both returned HTTP 200; the first configured legacy Compose Space repository returned HTTP 503 for the same marker. Pinned Compose Multiplatform plugin, Material3 and Navigation3 UI exist on Maven Central. Removed that legacy repository in root settings while retaining Google, Maven Central, plugin portal and JitPack; no plugin or dependency version changed. Full CI confirmation pending.
