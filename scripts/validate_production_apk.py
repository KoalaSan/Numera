#!/usr/bin/env python3
"""Validate the *unsigned* production build without keys or release metadata."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', type=Path)
    parser.add_argument('--aapt', required=True)
    parser.add_argument('--apksigner', required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    configured = tomllib.loads((ROOT / 'gradle/libs.versions.toml').read_text())['versions']
    expected_code = int(configured['versionCode'])
    expected_name = configured['versionName']
    require(expected_code > 0 and bool(re.fullmatch(r'\d+\.\d+\.\d+', expected_name)), 'Invalid release version configuration')
    badging = subprocess.check_output([args.aapt, 'dump', 'badging', str(args.apk)], text=True)
    pkg = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging, re.M)
    require(pkg is not None, 'Missing APK identity')
    require(pkg[1] == 'es.koalasan.numera', 'Unexpected or debug package')
    require(int(pkg[2]) == expected_code and pkg[3] == expected_name, 'APK version differs from Gradle version')
    require('application-debuggable' not in badging, 'Release APK is debuggable')
    require("sdkVersion:'23'" in badging and "targetSdkVersion:'36'" in badging, 'Unexpected SDK requirements')
    require("launchable-activity: name='com.sadellie.unitto.MainActivity'" in badging, 'Launcher entry point missing')
    require(subprocess.run([args.apksigner, 'verify', str(args.apk)], capture_output=True).returncode != 0, 'APK already signed; refusing unsigned validation')
    with zipfile.ZipFile(args.apk) as archive:
        require(archive.testzip() is None, 'APK ZIP CRC validation failed')
        require(not any(re.fullmatch(r'META-INF/[^/]+\.(?:SF|RSA|DSA|EC)', name, re.I) for name in archive.namelist()), 'Unexpected JAR signing files')
    with args.apk.open('rb') as f:
        digest = hashlib.file_digest(f, 'sha256').hexdigest()
    summary = dict(packageName=pkg[1], versionCode=expected_code, versionName=expected_name,
                   debuggable=False, unsigned=True, sha256=digest, sizeBytes=args.apk.stat().st_size)
    args.output.write_text(json.dumps(summary, indent=2) + '\n')
    print('Unsigned production build validated. Not installable or publishable until signed by the authorized persistent key.')
    print(json.dumps(summary))


if __name__ == '__main__':
    main()
