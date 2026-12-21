"""Preview by default. Delete release objects only, never Git refs."""
import argparse
import json
import subprocess

REPO = 'repos/emtun1110/isekai'
# Keep in sync with the baseline downloaded by pack_maydao_overlay.py workflows.
BASES = {'v0.1.1'}


def api(path, *args):
    return subprocess.check_output(['gh', 'api', REPO + path, *args], text=True)


def pages(path):
    lines = api(path + '?per_page=100', '--paginate', '--jq', '.[] | @json')
    return [json.loads(line) for line in lines.splitlines()]


def plan(releases, tags, latest):
    public = sorted((r for r in releases if not r['draft']),
                    key=lambda r: r['published_at'], reverse=True)
    names = [r['tag_name'] for r in public]
    if len(set(names)) != len(names) or not BASES <= set(names) <= tags:
        raise ValueError('Missing base, missing tag or inconsistent release list')
    stable = [r for r in public if not r['prerelease'] and r['tag_name'] not in BASES]
    if len(stable) < 3 or stable[0]['tag_name'] != latest:
        raise ValueError('Check stable releases and Latest before pruning')
    keep = BASES.union(r['tag_name'] for r in stable[:3])
    for r in public:
        if r['tag_name'] not in keep:
            continue
        version = r['tag_name'].removeprefix('v')
        required = {f'ISEKAI-{version}-Client.mrpack', f'Isekai-{version}-Server.zip',
                    'CAP-NHAT-CLIENT.bat', 'CAP-NHAT-SERVER.bat', 'SHA256.txt'}
        required.update({'CAP-NHAT-BOTH.bat', 'MODS.txt', 'Smart-Client.zip', 'Smart-Server.zip'})
        if not required <= {a['name'] for a in r['assets']
                            if a['state'] == 'uploaded' and a['size'] > 0}:
            raise ValueError('Incomplete release ' + version)
    # A fresh preview must not displace a working stable release.
    cutoff = stable[2]['published_at']
    return [r for r in public if r['tag_name'] not in keep and r['published_at'] < cutoff]


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()
    releases = pages('/releases')
    tags = {t['name'] for t in pages('/tags')}
    latest = json.loads(api('/releases/latest'))['tag_name']
    candidates = plan(releases, tags, latest)
    print('Keep:', ', '.join(r['tag_name'] for r in releases if not r['draft'] and r not in candidates))
    print('Eligible:', len(candidates))
    for release in candidates:
        print('DELETE' if args.apply else 'Preview', release['tag_name'], flush=True)
        if args.apply:
            path = '/releases/' + str(release['id'])
            current = json.loads(api(path))
            if current['updated_at'] != release['updated_at'] or current['tag_name'] != release['tag_name'] or current['draft']:
                raise ValueError('Release changed during cleanup')
            if json.loads(api('/releases/latest'))['tag_name'] != latest:
                raise ValueError('Latest changed during cleanup')
            api(path, '-X', 'DELETE')
