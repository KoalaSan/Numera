"""Check source wiring and semantic palette, without claiming an Android build."""
import json
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
ANDROID = '{http://schemas.android.com/apk/res/android}'


class IntegrationTest(unittest.TestCase):
    def test_identity_and_update_provider(self):
        gradle = (ROOT / 'androidApp/build.gradle.kts').read_text()
        self.assertIn('applicationId = "es.koalasan.numera"', gradle)
        manifest = ET.parse(ROOT / 'androidApp/src/main/AndroidManifest.xml')
        permissions = {el.get(ANDROID+'name') for el in manifest.findall('uses-permission')}
        self.assertIn('android.permission.INTERNET', permissions)
        self.assertIn('android.permission.REQUEST_INSTALL_PACKAGES', permissions)
        providers = manifest.findall('application/provider')
        provider, = [el for el in providers if el.get(ANDROID+'authorities') == '${applicationId}.suiteupdates']
        self.assertEqual(provider.get(ANDROID+'name'), 'androidx.core.content.FileProvider')
        self.assertEqual(provider.get(ANDROID+'exported'), 'false')
        self.assertEqual(provider.get(ANDROID+'grantUriPermissions'), 'true')
        paths = ET.parse(ROOT / 'androidApp/src/main/res/xml/suite_update_paths.xml')
        self.assertEqual(len(paths.getroot()), 1)
        self.assertEqual(paths.getroot()[0].tag, 'cache-path')
        self.assertEqual(paths.getroot()[0].get('path'), 'suite-updates/')
        activity = (ROOT / 'androidApp/src/main/kotlin/com/sadellie/unitto/MainActivity.kt').read_text()
        self.assertIn('SuiteUpdates.attach(', activity)
        self.assertIn('event == Lifecycle.Event.ON_START', activity)
        self.assertIn('if (!welcomePending) lifecycle.addObserver(observer)', activity)
        self.assertIn('SuiteUpdates.checkNow(this@MainActivity, "KoalaSan/Numera")', activity)
        about = (ROOT / 'feature/settings/src/commonMain/kotlin/com/sadellie/unitto/feature/settings/about/AboutScreen.kt').read_text()
        self.assertIn('LocalSuiteUpdateCheck.current', about)
        self.assertIn('onClick = checkNow', about)
        settings = (ROOT / 'feature/settings/src/commonMain/kotlin/com/sadellie/unitto/feature/settings/SettingsScreen.kt').read_text()
        self.assertIn('LocalSuiteUpdateCheck.current?.let { checkNow ->', settings)
        self.assertIn('onClick = checkNow', settings)

    def test_onboarding_wiring_and_localization(self):
        main = ROOT / 'androidApp/src/main'
        activity = (main / 'kotlin/com/sadellie/unitto/MainActivity.kt').read_text()
        self.assertIn('shouldShowFirstRun(', activity)
        self.assertIn('if (selection != null)', activity)
        self.assertIn('welcomePrefs.edit().putBoolean(FIRST_RUN_COMPLETED, true).commit()', activity)
        welcome = (main / 'kotlin/com/sadellie/unitto/NumeraWelcomeScreen.kt').read_text()
        self.assertIn('onClick = { finish(null) }', welcome)
        self.assertIn('onClick = { finish(FirstRunSelection(', welcome)
        translations = []
        for locale in ('values', 'values-es'):
            xml = ET.parse(main / 'res' / locale / 'strings_welcome.xml')
            translations.append({item.attrib['name'] for item in xml.getroot()})
        self.assertEqual(translations[0], translations[1])
        self.assertIn('numera_welcome_skip', translations[0])

    def test_shared_palette_is_fixed_and_complete(self):
        tokens = json.loads((ROOT / 'docs/suite-palette.json').read_text())
        palette = (ROOT / 'core/designsystem/src/commonMain/kotlin/com/sadellie/unitto/core/designsystem/theme/ColorSchemes.kt').read_text()
        for mode, block in zip(('light', 'dark'), palette.split('ColorScheme(\n')[1:], strict=True):
            parsed = dict(re.findall(r'(\w+) = Color\(0xFF([0-9A-F]{6})\)', block.split('  )\n}')[0]))
            self.assertEqual(len(parsed), 48)
            for k, v in tokens[mode].items():
                self.assertEqual(parsed[k], v[1:], f'{mode} {k}')
        amoled = (ROOT / 'core/themmo/src/commonMain/kotlin/io/github/sadellie/themmo/ProvideColorScheme.kt').read_text()
        for key, val in tokens['amoledOverrides'].items():
            self.assertIn(f'{key} = Color(0xFF{val[1:]})', amoled)
        defaults = (ROOT / 'core/datastore/src/commonMain/kotlin/com/sadellie/unitto/core/datastore/UserPreferencesRepository.kt').read_text()
        self.assertIn('val enableDynamicTheme: Boolean\n      get() = false', defaults)

    def test_optional_diagnostics(self):
        activity = (ROOT / 'androidApp/src/main/kotlin/com/sadellie/unitto/MainActivity.kt').read_text()
        application = (ROOT / 'sharedApp/src/androidMain/kotlin/com/sadellie/unitto/UnittoApplication.kt').read_text()
        about = (ROOT / 'feature/settings/src/commonMain/kotlin/com/sadellie/unitto/feature/settings/about/AboutScreen.kt').read_text()
        helper = (ROOT / 'sharedApp/src/androidMain/kotlin/es/koalasan/suite/report/SuiteReports.kt').read_text()
        self.assertIn('SuiteReports.install(applicationContext)', application)
        self.assertIn('SuiteReports.show(this@MainActivity, "KoalaSan/Numera")', activity)
        self.assertIn('LocalSuiteReport.current', about)
        self.assertIn('onClick = report', about)
        self.assertIn('isChecked = false', helper)
        self.assertIn('Vista previa', helper)
        self.assertIn('Tú decides si lo publicas.', helper)
        self.assertNotIn('HttpURLConnection', helper)
        self.assertNotIn('getLogcat', helper)
        self.assertIn('clear diagnostics', helper.lower())

    def test_legacy_maven_repository_removed(self):
        settings = (ROOT / 'settings.gradle.kts').read_text()
        self.assertNotIn('maven.pkg.jetbrains.space', settings)
        self.assertGreaterEqual(settings.count('google()'), 2)
        self.assertGreaterEqual(settings.count('mavenCentral()'), 2)

    def test_resource_xml(self):
        resources = list((ROOT / 'androidApp/src').rglob('*.xml')) + list((ROOT / 'core/common/src/commonMain/composeResources').rglob('strings.xml'))
        self.assertTrue(resources)
        for path in resources:
            with self.subTest(path=path.name):
                ET.parse(path)


if __name__ == '__main__':
    unittest.main()
