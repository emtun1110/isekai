"""Single release contract for pack, publish and live Windows validation."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, re, sys, subprocess

SIDES = ('CLIENT','SERVER','BOTH')
BATS = tuple('CAP-NHAT-'+side+'.bat' for side in SIDES)

def assets(version):
    if not re.fullmatch(r'\d+\.\d+\.\d+', version):
        raise ValueError(version)
    return (f'ISEKAI-{version}-Client.mrpack', f'Isekai-{version}-Server.zip', *BATS, "MODS.txt")+(( "Smart-Client.zip","Smart-Server.zip") if version in ("0.1.1","0.1.2","0.1.3","0.1.4","0.1.5","0.1.6","0.1.7","0.1.8","0.1.9","0.1.10","0.1.11","0.1.12","0.1.13","0.1.14","0.1.15","0.1.16","0.1.17","0.1.18","0.1.19","0.1.20","0.1.21","0.2.0","0.2.1","0.2.2","0.3.0","0.3.1","0.3.2","0.3.3","0.3.4","0.3.5","0.3.6","0.3.7","0.3.8","0.3.9","0.3.10","0.3.11","0.3.12","0.3.13","0.3.14","0.3.15","0.3.16","0.3.17","0.3.18","0.3.19","0.3.20","0.3.21","0.3.22","0.3.23","0.3.24","0.3.25","0.3.26","0.3.27","0.3.28","0.3.29","0.3.30","0.3.31","0.3.32","0.3.33","0.3.34","0.3.35","0.3.36","0.3.37","0.3.38","0.3.39","0.3.40","0.3.41","0.3.42","0.3.43","0.3.44","0.3.45","0.3.46","0.3.47","0.3.48","0.3.49","0.3.50","0.3.51","0.3.52","0.3.53","0.3.54","0.3.55","0.3.56") else ())

def external_pins(version):
    import json
    root=Path(__file__).resolve().parent
    records=json.loads((root/'gear0328/dependencies.json').read_text())
    if tuple(map(int,version.split('.'))) >= (0,3,34):
        records.append(json.loads((root/'world0334/ysm-dependency.json').read_text()))
    if tuple(map(int,version.split('.'))) >= (0,3,48):
        records.append(json.loads((root/'astral048/photon-dependency.json').read_text()))
    return {d['name']:(d['sha256'],d['url']) for d in records}

def catalog(directory,version):
    rows=[]
    for name,side,prefix in zip(assets(version),SIDES,['overrides/mods/','Server/mods/']):
        with ZipFile(directory/name) as archive:
            if side=="SERVER":
                digest=hashlib.sha256(archive.read('CHAY-SERVER.bat')).hexdigest()
                rows.append(f'LAUNCHER\t{digest}\tCHAY-SERVER.bat\n')
                if tuple(map(int,version.split("."))) >= (0,1,13) and version.startswith("0."):
                    for helper in ("Server/SHA256.txt","Server/backup/Backup.class"):
                        digest=hashlib.sha256(archive.read(helper)).hexdigest()
                        rows.append(f'SUPPORT\t{digest}\t{helper}\n')
            for path in sorted(archive.namelist()):
                if path.startswith(prefix) and path.endswith('.jar'):
                    digest=hashlib.sha256(archive.read(path)).hexdigest()
                    rows.append(f'{side}\t{digest}\t{path[len(prefix):]}\n')
            if 'EXTERNAL-MODS.tsv' in archive.namelist():
                pinned=external_pins(version)
                external={}
                for row in archive.read('EXTERNAL-MODS.tsv').decode('ascii').splitlines():
                    name,digest,url=row.split('\t')
                    if pinned.get(name)!=(digest,url) or name in external or prefix+'mods/'+name in archive.namelist():raise ValueError('Invalid external dependency '+name)
                    external[name]=digest
                if set(external)!=set(pinned):raise ValueError('Incomplete external dependencies')
                for name,digest in sorted(external.items()):rows.append(f'{side}\t{digest}\t{name}\n')
    return ''.join(rows).encode()

def verify(directory, version):
    if (directory/'MODS.txt').read_bytes()!=catalog(directory,version):
        raise ValueError('Incorrect mod index')
    names = assets(version)
    if version in ("0.3.0","0.3.1","0.3.2","0.3.3","0.3.4","0.3.5","0.3.6","0.3.7","0.3.8","0.3.9","0.3.10","0.3.11","0.3.12","0.3.13","0.3.14","0.3.15","0.3.16","0.3.17","0.3.18","0.3.19","0.3.20","0.3.21","0.3.22","0.3.23","0.3.24","0.3.25","0.3.26","0.3.27","0.3.28","0.3.29","0.3.30","0.3.31","0.3.32","0.3.33","0.3.34","0.3.35","0.3.36","0.3.37","0.3.38","0.3.39","0.3.40","0.3.41","0.3.42","0.3.43","0.3.44","0.3.45","0.3.46","0.3.47","0.3.48","0.3.49","0.3.50","0.3.51","0.3.52","0.3.53","0.3.54","0.3.55","0.3.56") and (directory/'SUA-RPG.zip').exists():
        names=(*names,'SUA-RPG.zip')
    # Only the signed-off 0.3.21 hotfix has different embedded launchers.
    legacy_hotfix = (version=='0.3.21' and hashlib.sha256((directory/'SHA256.txt').read_bytes()).hexdigest() in (
                      '1f515e147c5432b1cccb49a8d1074e9b47ca761860ddcd96740bcb4bcf4199cd',
                      'f05e9b89e5278a89b0f631b385a6a943f9de35ea84fe6fe6ed42ba73173925e3'))
    # Official BAT 6.0-only rollout leaves the already verified v0.3.24 game packages untouched.
    # Permit this single exact frozen set of payloads, and require its embedded 5.0 BAT hashes.
    legacy_0324 = False
    old_0324 = {
        'ISEKAI-0.3.24-Client.mrpack':'f12b3765dcc4584b16c72c1d4570593fefbe16170c43254ed088565713ee1205',
        'Isekai-0.3.24-Server.zip':'b873609a2e453cba04c38d97104f75dcdf411c60cef93faf390d6a1187f4137e',
        'MODS.txt':'c559bc19d02f1f8232d9db78e9aa30ed3c3e37f3adab6441b928222b9b34d83a',
        'Smart-Client.zip':'ac7ef2ca06462d4931bc8926e3405703b5d4d05cf6cbcac8b6fb8cba9bbd951d',
        'Smart-Server.zip':'7cd3a8a4cf97be469ab594441ad1ea509b02a14407f6939a216feb1a5d7dc69e',
        'SUA-RPG.zip':'360014841d7f10fdcff24b67f8bc4dff74b175c9a1ed0ef7174665202d599142',
    }
    if version=='0.3.24':
        legacy_0324=all((directory/n).is_file() and hashlib.sha256((directory/n).read_bytes()).hexdigest()==h for n,h in old_0324.items())
        legacy_0324=legacy_0324 and all((directory/n).read_bytes().splitlines()[1]==b'::ISEKAI '+side.lower().encode()+b' 6.0' for side,n in zip(SIDES,BATS))
    embedded_0324=('bc98b5ad171c7f433f346d7b1aeb783c2d07f72f1eb1be1452bc3fc87cf10c7b',
                   '27a3423ce16c581b9b3aaf39dd7e1f2fd237a382d5f4a8529e23c78ce8220eb3')
    modern = tuple(map(int, version.split('.'))) >= (0,3,21) and not legacy_hotfix
    rows = (directory/'SHA256.txt').read_text().splitlines()
    expected = [f'{hashlib.sha256((directory/name).read_bytes()).hexdigest()}  {name}' for name in names]
    if sorted(rows)!=sorted(expected):
        raise ValueError('Incomplete, duplicate or incorrect SHA256.txt')
    for side,name in zip(SIDES,BATS):
        content=(directory/name).read_bytes()
        if modern:
            marker=re.fullmatch(rb'::ISEKAI '+side.lower().encode()+rb' (\d+)\.(\d+)',content.splitlines()[1])
            if not marker or tuple(map(int,marker.groups())) < (5,0):
                raise ValueError('Updater 5.0 or newer required: '+name)
        if not content.startswith(b'@echo off\r\n::ISEKAI '+side.lower().encode()+b' ') or b'::DATA ' not in content:
            raise ValueError(name)
    for i,prefix in enumerate(('overrides/','')):
        with ZipFile(directory/names[i]) as z:
            if legacy_0324:
                if hashlib.sha256(z.read(prefix+BATS[i])).hexdigest()!=embedded_0324[i]:
                    raise ValueError('Frozen embedded BAT mismatch: '+names[i])
            elif not legacy_hotfix and z.read(prefix+BATS[i])!=(directory/BATS[i]).read_bytes():
                raise ValueError('Pack mismatch: '+names[i])
        if modern:
            with ZipFile(directory/('Smart-Server.zip' if i else 'Smart-Client.zip')) as smart:
                if legacy_0324:
                    if hashlib.sha256(smart.read(prefix+BATS[i])).hexdigest()!=embedded_0324[i]:
                        raise ValueError('Frozen Smart BAT mismatch: '+BATS[i])
                elif smart.read(prefix+BATS[i])!=(directory/BATS[i]).read_bytes():
                    raise ValueError('Smart launcher mismatch: '+BATS[i])
                if version in ('0.3.28','0.3.29','0.3.30','0.3.31','0.3.32','0.3.33','0.3.34','0.3.35','0.3.36','0.3.37','0.3.38','0.3.39','0.3.40','0.3.41','0.3.42','0.3.43','0.3.44','0.3.45','0.3.46','0.3.47','0.3.48','0.3.49','0.3.50','0.3.51','0.3.52','0.3.53','0.3.54','0.3.55','0.3.56'):
                    with ZipFile(directory/names[i]) as full:
                        if smart.read('EXTERNAL-MODS.tsv')!=full.read('EXTERNAL-MODS.tsv'):raise ValueError('External manifest mismatch')
    return [str(directory/name) for name in (*names,'SHA256.txt')]

if __name__=='__main__':
    version,commit,title,notes=sys.argv[1:]
    files=verify(Path('staging'),version)
    subprocess.run(['gh','release','create','v'+version,*files,'--target',commit,'--latest',
                    '--title',title,'--notes-file',notes],check=True)
    # GITHUB_TOKEN releases do not trigger the ordinary release event.
    if subprocess.run(['gh', 'api', 'repos/emtun1110/isekai/dispatches', '-X', 'POST',
                       '-f', 'event_type=isekai-release-ready']).returncode:
        print('::warning::Release published. Scheduled retention will retry cleanup.')


