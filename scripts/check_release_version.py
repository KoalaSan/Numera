#!/usr/bin/env python3
"""Fail closed when the proposed Numera version would not advance public stable releases."""
import json
from pathlib import Path
import re
import tomllib
from urllib.parse import urlparse
from urllib.request import HTTPRedirectHandler, Request, build_opener

ROOT = Path(__file__).resolve().parents[1]
REPO = 'KoalaSan/Numera'
RELEASES = f'https://api.github.com/repos/{REPO}/releases'
HOSTS = {'api.github.com', 'github.com', 'release-assets.githubusercontent.com', 'objects.githubusercontent.com'}


def allowed(url):
    u = urlparse(url)
    return u.scheme == 'https' and u.hostname in HOSTS and u.username is None and u.password is None and u.port in (None, 443)


class SafeRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if not allowed(newurl):
            raise ValueError('Non-GitHub HTTPS redirect')
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def read_json(url, cap):
    if not allowed(url):
        raise ValueError('Unexpected public release URL')
    req = Request(url, headers={'User-Agent': 'Numera-version-validation', 'Accept': 'application/json'})
    with build_opener(SafeRedirect()).open(req, timeout=30) as resp:
        body = resp.read(cap + 1)
    if len(body) > cap:
        raise ValueError('Release metadata exceeds configured limit')
    return json.loads(body)


def semver(name):
    if not isinstance(name, str) or not re.fullmatch(r'\d+\.\d+\.\d+', name):
        raise ValueError('Expected numeric semantic version')
    return tuple(map(int, name.split('.')))


def validate_advance(new_code, new_name, prior):
    if type(new_code) is not int or new_code < 1:
        raise ValueError('Expected positive integer versionCode')
    name = semver(new_name)
    for tag, meta in prior:
        if not isinstance(meta, dict) or meta.get('packageName') != 'es.koalasan.numera':
            raise ValueError('Existing release metadata has a different package')
        code = meta.get('versionCode')
        if type(code) is not int or code < 1 or tag != 'v' + str(meta.get('versionName')):
            raise ValueError('Invalid previous release version metadata')
        if new_code <= code or name <= semver(meta['versionName']):
            raise ValueError('Proposed versionCode and versionName must both exceed every prior stable release')


def previous_stable():
    for page in range(1, 21):
        items = read_json(f'{RELEASES}?per_page=100&page={page}', 20 * 1024 * 1024)
        if not isinstance(items, list):
            raise ValueError('Unexpected GitHub release list')
        for release in items:
            if release.get('draft') or release.get('prerelease'):
                continue
            tag = release.get('tag_name')
            if not isinstance(tag, str) or not re.fullmatch(r'v\d+\.\d+\.\d+', tag):
                raise ValueError('Stable release tag not compatible with updater')
            base = f'https://github.com/{REPO}/releases/download/{tag}/'
            assets = [a for a in release.get('assets', []) if a.get('name') == 'update.json' and a.get('state') == 'uploaded']
            if len(assets) != 1 or assets[0].get('browser_download_url') != base + 'update.json':
                raise ValueError('Existing stable release lacks its exact update.json asset')
            yield tag, read_json(base + 'update.json', 64 * 1024)
        if len(items) < 100:
            return
    raise ValueError('Too many releases; review version history manually')


def main():
    versions = tomllib.loads((ROOT / 'gradle/libs.versions.toml').read_text())['versions']
    code, name = int(versions['versionCode']), versions['versionName']
    prior = list(previous_stable())
    validate_advance(code, name, prior)
    print(f'Numera {name} ({code}) advances {len(prior)} published stable release(s).')


if __name__ == '__main__':
    main()
