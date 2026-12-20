"""Preview by default. Delete release objects only, never Git refs."""
import argparse
import json
import subprocess

REPO = 'repos/emtun1110/isekai'
# v2/build.py (two JARs), five.yml and vanbao-341.yml respectively.
BASES = {'v1.1.2-beta.6.5', 'v2.0.0', 'v2.0.1', 'v3.4.0'}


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
    stable = [r for r in public if not r['prerelease']]
    if len(stable) < 3 or stable[0]['tag_name'] != latest:
        raise ValueError('Check stable releases and Latest before pruning')
    keep = BASES.union(names[:3])
    for r in stable[:3]:
        version = r['tag_name'].removeprefix('v')
        required = {f'ISEKAI-{version}-Client.mrpack', f'Isekai-{version}-Server.zip',
                    'CAP-NHAT-CLIENT.bat', 'CAP-NHAT-SERVER.bat', 'SHA256.txt'}
        if tuple(map(int, version.split('.'))) >= (3,8,1):
            required.add('CAP-NHAT-BOTH.bat')
        if tuple(map(int,version.split('.'))) >= (3,8,2):
            required.add('MODS.txt')
        if not required <= {a['name'] for a in r['assets']
                            if a['state'] == 'uploaded' and a['size'] > 0}:
            raise ValueError('Incomplete release ' + version)
        keep.add(r['tag_name'])
    return [r for r in public if r['tag_name'] not in keep]


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()
    releases = pages('/releases')
    tags = {t['name'] for t in pages('/tags')}
    latest = json.loads(api('/releases/latest'))['tag_name']
    for release in plan(releases, tags, latest):
        print('DELETE' if args.apply else 'Preview', release['tag_name'], flush=True)
        if args.apply:
            path = '/releases/' + str(release['id'])
            current = json.loads(api(path))
            if current['updated_at'] != release['updated_at'] or current['tag_name'] != release['tag_name'] or current['draft']:
                raise ValueError('Release changed during cleanup')
            api(path, '-X', 'DELETE')
