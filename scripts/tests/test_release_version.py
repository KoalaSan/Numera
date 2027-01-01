import sys
import unittest
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from check_release_version import validate_advance, allowed


def prior(code=1, name='0.1.0', package='es.koalasan.numera'):
    return [('v' + name, {'packageName': package, 'versionCode': code, 'versionName': name})]


class ReleaseVersionTest(unittest.TestCase):
    def test_first_release(self):
        validate_advance(1, '0.1.0', [])

    def test_new_release(self):
        validate_advance(2, '0.1.1', prior())

    def test_both_version_fields_must_advance(self):
        for code, name in ((1, '0.1.1'), (2, '0.1.0'), (2, '0.0.9')):
            with self.subTest(code=code, name=name), self.assertRaises(ValueError):
                validate_advance(code, name, prior())

    def test_all_stable_releases_checked(self):
        with self.assertRaises(ValueError):
            validate_advance(3, '0.2.0', prior() + prior(7, '0.7.0'))

    def test_prior_wrong_package_fails(self):
        with self.assertRaises(ValueError):
            validate_advance(2, '0.1.1', prior(package='es.koalasan.numera.debug'))

    def test_github_https_hosts_only(self):
        self.assertTrue(allowed('https://github.com/KoalaSan/Numera/releases/download/v0.1.0/update.json'))
        for url in ('http://github.com/a', 'https://github.com.example.com/a', 'https://user@github.com/a', 'https://github.com:82/a'):
            self.assertFalse(allowed(url))


if __name__ == '__main__':
    unittest.main()
