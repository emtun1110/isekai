import unittest
from retention import plan


def release(n):
    v = f'0.1.{n}'
    files = [f'ISEKAI-{v}-Client.mrpack', f'Isekai-{v}-Server.zip', 'SHA256.txt',
             'CAP-NHAT-CLIENT.bat', 'CAP-NHAT-SERVER.bat', 'CAP-NHAT-BOTH.bat',
             'MODS.txt', 'Smart-Client.zip', 'Smart-Server.zip']
    return dict(tag_name='v'+v, published_at=f'2026-12-{n:02}T10:00:00Z',
                draft=False, prerelease=False,
                assets=[dict(name=x, state='uploaded', size=1) for x in files])


class Retention(unittest.TestCase):
    def setUp(self):
        self.rows = [release(n) for n in (14, 1, 17, 15, 16)]
        self.tags = {r['tag_name'] for r in self.rows}

    def test_next_and_repeat(self):
        old = plan(self.rows, self.tags, 'v0.1.17')
        self.assertEqual(old, [self.rows[0]])
        self.assertEqual(plan(self.rows[1:], self.tags, 'v0.1.17'), [])

    def test_draft_and_preview(self):
        self.rows += [dict(release(2), draft=True), dict(release(18), prerelease=True)]
        self.tags.add('v0.1.18')
        self.assertEqual(plan(self.rows, self.tags, 'v0.1.17'), [self.rows[0]])

    def test_guards(self):
        for rows, tags, latest in [(self.rows, self.tags, 'v0.1.16'),
                                   (self.rows, self.tags-{'v0.1.14'}, 'v0.1.17'),
                                   (self.rows[2:], self.tags, 'v0.1.17'),
                                   (self.rows[1:4], self.tags, 'v0.1.17')]:
            with self.assertRaises(ValueError):
                plan(rows, tags, latest)
        for i in (1, 2):
            rows = self.rows.copy()
            rows[i] = dict(rows[i], assets=rows[i]['assets'][:-1])
            with self.assertRaises(ValueError):
                plan(rows, self.tags, 'v0.1.17')


if __name__ == '__main__':
    unittest.main()
