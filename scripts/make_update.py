#!/usr/bin/env python3
"""Generate updater metadata only after a stable APK signature/identity is verified.

Usage: python scripts/make_update.py <apk> --aapt <path> --apksigner <path> \
--expected-cert-sha256 <certificate fingerprint> --output <update.json>

The manifest does not sign, publish, or modify the APK. The expected certificate
fingerprint must come from the authorized release signing identity, not from an
untrusted APK or an arbitrary debug key.
"""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('apk', type=Path)
parser.add_argument('--aapt', required=True)
parser.add_argument('--apksigner', required=True)
parser.add_argument('--expected-cert-sha256', required=True)
parser.add_argument('--output', type=Path, default=Path('update.json'))
a = parser.parse_args()
assert a.apk.is_file(), 'APK missing'
assert a.apk.suffix == '.apk', 'Expected APK file'
expected = a.expected_cert_sha256.replace(':', '').lower()
if not re.fullmatch(r'[0-9a-f]{64}', expected):
    parser.error('Expected certificate SHA-256 must contain exactly 64 hex digits')
certs = subprocess.check_output([a.apksigner, 'verify', '--print-certs', str(a.apk)], text=True)
actual = [x.lower() for x in re.findall(r'Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)', certs)]
if actual != [expected]:
    raise SystemExit('APK is not signed by the expected release certificate')
badging = subprocess.check_output([a.aapt, 'dump', 'badging', str(a.apk)], text=True)
match = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging, re.M)
if not match or match[1] != 'es.koalasan.numera':
    raise SystemExit('APK has the wrong (or debug) application ID')
if not re.fullmatch(r'\d+\.\d+\.\d+', match[3]) or int(match[2]) < 1:
    raise SystemExit('APK version is not a stable version')
if 'application-debuggable' in badging:
    raise SystemExit('Do not publish debug builds as stable releases')
with a.apk.open('rb') as f:
    digest = hashlib.file_digest(f, 'sha256').hexdigest()
manifest = dict(packageName=match[1], versionCode=int(match[2]), versionName=match[3], apkName=a.apk.name, sha256=digest)
a.output.write_text(json.dumps(manifest, indent=2) + '\n')
print(f'Verified stable APK {match[1]} version {match[3]} ({match[2]}); wrote {a.output}')
