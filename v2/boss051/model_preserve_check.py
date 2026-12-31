"""Verify visual assets and boss renderer are unchanged from approved official base."""
from zipfile import ZipFile
import sys
with ZipFile(sys.argv[1]) as base, ZipFile(sys.argv[2]) as candidate:
    def visual(z):
        return {n for n in z.namelist() if n.startswith('assets/') or n.endswith('.mixins.json') or 'BossSkin' in n}
    old, new = visual(base), visual(candidate)
    assert old == new, f'Unexpected visual entries: added {len(new-old)}, removed {len(old-new)}'
    changed = [n for n in old if base.read(n) != candidate.read(n)]
    assert not changed, f'Visual bytes changed: {changed[:10]}'
    assert not any('BossSkinPlan' in n for n in candidate.namelist()), 'Rejected model geometry present'
    print('OLD MODEL PRESERVATION PASS', len(old), 'exact original visual entries')
