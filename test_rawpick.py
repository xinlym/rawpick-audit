import io
import os
import subprocess
import sys
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path
from unittest.mock import patch

import rawpick


class Audit(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory(dir='.')
        self.addCleanup(tmp.cleanup)
        self.picks = Path(tmp.name) / 'picks'
        self.archive = Path(tmp.name) / 'archive'
        self.picks.mkdir()
        self.archive.mkdir()

    def audit(self, *args):
        return subprocess.run(
            [sys.executable, '-B', 'rawpick.py', *(args or (self.picks, self.archive))],
            text=True, capture_output=True)

    def test_unique(self):
        (self.picks / 'sun.jpg').touch()
        (self.archive / 'sun.cr3').touch()
        result = self.audit()
        self.assertEqual((result.returncode, result.stdout.splitlines()[:1], result.stderr),
                         (0, ['unique sun.jpg -> sun.cr3'], ''))

    def test_recursive(self):
        (self.picks / 'select').mkdir()
        (self.picks / 'select/sun.jpg').touch()
        (self.archive / 'day').mkdir()
        (self.archive / 'day/sun.cr3').touch()
        self.assertEqual(self.audit().stdout.splitlines()[:1],
                         ['unique select/sun.jpg -> day/sun.cr3'])

    def test_extensions(self):
        (self.picks / 'shot.JpEg').touch()
        (self.archive / 'shot.NEF').touch()
        self.assertIn('unique shot.JpEg -> shot.NEF', self.audit().stdout)

    def test_casefold(self):
        (self.picks / 'Straße.1.jpg').touch()
        (self.archive / 'STRASSE.1.arw').touch()
        self.assertIn('unique Straße.1.jpg -> STRASSE.1.arw', self.audit().stdout)

    def test_missing(self):
        (self.picks / 'x.jpg').touch()
        (self.archive / 'x.xmp').touch()
        result = self.audit()
        self.assertEqual((result.returncode, result.stdout.splitlines()[:1]),
                         (1, ['missing x.jpg']))

    def test_ambiguous(self):
        (self.picks / 'x.jpg').touch()
        for raw in ('x.nef', 'x.dng'):
            (self.archive / raw).touch()
        result = self.audit()
        self.assertEqual((result.returncode, result.stdout.splitlines()[:3]),
                         (1, ['ambiguous x.jpg', '  x.dng [x.dng]', '  x.nef [x.nef]']))

    def test_shortest_per_candidate(self):
        (self.picks / 'x.jpg').touch()
        for folder in ('z/other', 'b/day', 'a/day'):
            (self.archive / folder).mkdir(parents=True)
            (self.archive / folder / 'x.raf').touch()
        self.assertEqual(self.audit().stdout.splitlines()[1:4], [
            '  a/day/x.raf [a/day/x.raf]',
            '  b/day/x.raf [b/day/x.raf]',
            '  z/other/x.raf [other/x.raf]'])

    def test_suffix_of_another(self):
        (self.picks / 'x.jpg').touch()
        for folder in ('day', 'old/day'):
            (self.archive / folder).mkdir(parents=True)
            (self.archive / folder / 'x.raf').touch()
        self.assertEqual(self.audit().stdout.splitlines()[1:3], [
            '  day/x.raf [./day/x.raf]', '  old/day/x.raf [old/day/x.raf]'])

    def test_pick_order_and_repeated_stems(self):
        (self.picks / 'z.jpg').touch()
        (self.picks / 'a').mkdir()
        (self.picks / 'a/z.jpg').touch()
        self.assertEqual(self.audit().stdout.splitlines()[:2],
                         ['missing a/z.jpg', 'missing z.jpg'])

    def test_summary_per_pick(self):
        for name in ('a.jpg', 'b.jpeg', 'c.jpg', 'd.jpg'):
            (self.picks / name).touch()
        for name in ('a.arw', 'a.orf', 'a.dng', 'd.rw2'):
            (self.archive / name).touch()
        self.assertEqual(self.audit().stdout.splitlines()[-1],
                         'summary total=4 unique=1 missing=2 ambiguous=1')

    def test_usage(self):
        result = self.audit(self.picks)
        self.assertEqual((result.returncode, result.stdout, 'usage:' in result.stderr),
                         (2, '', True))

    def test_no_picks(self):
        (self.picks / 'not.jpg').mkdir()
        (self.picks / 'index.txt').touch()
        result = self.audit()
        self.assertEqual((result.returncode, result.stdout, 'no JPEG' in result.stderr),
                         (2, '', True))

    def test_invalid_directory(self):
        (self.picks / 'x.jpg').touch()
        (self.archive / 'bad-file').touch()
        for bad in (self.archive / 'bad-file', self.archive / 'bad-missing'):
            for args in ((self.picks, bad), (bad, self.archive)):
                result = self.audit(*args)
                self.assertEqual((result.returncode, result.stdout, 'bad' in result.stderr),
                                 (2, '', True))

    def test_scan_error_prevents_partial_report(self):
        (self.picks / 'x.jpg').touch()
        (self.archive / 'x.nef').touch()
        blocked = self.archive / 'blocked'
        blocked.mkdir()
        scan = os.scandir

        def deny(path):
            if Path(path) == blocked:
                raise PermissionError('blocked')
            return scan(path)

        out, err = io.StringIO(), io.StringIO()
        with patch.object(sys, 'argv', ['rawpick.py', str(self.picks), str(self.archive)]):
            with patch('os.scandir', deny), redirect_stdout(out), redirect_stderr(err):
                with self.assertRaises(SystemExit) as stop:
                    rawpick.cli()
        self.assertEqual((stop.exception.code, out.getvalue(), 'blocked' in err.getvalue()),
                         (2, '', True))

    def test_skip_links(self):
        (self.picks / 'x.jpg').touch()
        (self.picks / 'alias.jpg').symlink_to('x.jpg')
        (self.archive / 'x.dng').touch()
        (self.archive / 'x.orf').symlink_to('x.dng')
        (self.archive / 'sub').mkdir()
        (self.archive / 'sub/y.nef').touch()
        (self.archive / 'alias').symlink_to('sub', target_is_directory=True)
        (self.picks / 'y.jpg').touch()
        self.assertEqual(self.audit().stdout.splitlines()[-1],
                         'summary total=2 unique=2 missing=0 ambiguous=0')

    def test_linked_input(self):
        (self.picks / 'x.jpg').touch()
        link = self.archive / 'link'
        link.symlink_to('../picks', target_is_directory=True)
        result = self.audit(link, self.archive)
        self.assertEqual((result.returncode, result.stdout, 'link' in result.stderr),
                         (2, '', True))

    def test_linked_parent(self):
        (self.picks / 'x.jpg').touch()
        (self.archive / 'day').mkdir()
        link = self.picks / 'link'
        link.symlink_to('../archive', target_is_directory=True)
        self.assertEqual(self.audit(self.picks, link / 'day').returncode, 2)


if __name__ == '__main__':
    unittest.main()
