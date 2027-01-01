"""Pure host tests; fake signing/aapt output is not Android APK verification."""
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

TOOL = Path(__file__).resolve().parents[1] / 'make_update.py'
CERT = 'a' * 64
BAD_CERT = 'b' * 64


class ManifestTest(unittest.TestCase):
    def run_tool(self, package='es.koalasan.numera', signer=CERT, debuggable=False):
        with tempfile.TemporaryDirectory() as work:
            work = Path(work)
            apk = work / 'Numera.apk'
            apk.write_bytes(b'fake apk content')
            aapt = work / 'fake-aapt'
            aapt.write_text('#!/bin/sh\n' + f'echo "package: name=\'{package}\' versionCode=\'1\' versionName=\'0.1.0\'"\n' + ('echo application-debuggable\n' if debuggable else ''))
            aapt.chmod(0o700)
            sign = work / 'fake-apksigner'
            sign.write_text(f'#!/bin/sh\necho "Signer #1 certificate SHA-256 digest: {signer}"\n')
            sign.chmod(0o700)
            manifest = work / 'update.json'
            result = subprocess.run([sys.executable, str(TOOL), str(apk), '--aapt', str(aapt), '--apksigner', str(sign), '--expected-cert-sha256', CERT, '--output', str(manifest)], capture_output=True, text=True)
            value = json.loads(manifest.read_text()) if manifest.exists() else None
            return result, value

    def test_correct_verified_data(self):
        result, manifest = self.run_tool()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(manifest, dict(packageName='es.koalasan.numera', versionCode=1, versionName='0.1.0', apkName='Numera.apk', sha256=hashlib.sha256(b'fake apk content').hexdigest()))

    def test_wrong_package(self):
        result, manifest = self.run_tool(package='es.koalasan.numera.debug')
        self.assertNotEqual(result.returncode, 0)
        self.assertIsNone(manifest)

    def test_wrong_certificate(self):
        result, manifest = self.run_tool(signer=BAD_CERT)
        self.assertNotEqual(result.returncode, 0)
        self.assertIsNone(manifest)

    def test_debuggable(self):
        result, manifest = self.run_tool(debuggable=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertIsNone(manifest)


if __name__ == '__main__':
    unittest.main()
