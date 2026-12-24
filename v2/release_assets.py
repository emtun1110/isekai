"""Single release contract for pack, publish and live Windows validation."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, re, sys, subprocess

SIDES = ('CLIENT','SERVER','BOTH')
BATS = tuple('CAP-NHAT-'+side+'.bat' for side in SIDES)

def assets(version):
    if not re.fullmatch(r'\d+\.\d+\.\d+', version):
        raise ValueError(version)
    return (f'ISEKAI-{version}-Client.mrpack', f'Isekai-{version}-Server.zip', *BATS, "MODS.txt")+(( "Smart-Client.zip","Smart-Server.zip") if version in ("0.1.1","0.1.2","0.1.3","0.1.4","0.1.5","0.1.6","0.1.7","0.1.8","0.1.9","0.1.10","0.1.11","0.1.12","0.1.13","0.1.14","0.1.15","0.1.16","0.1.17","0.1.18","0.1.19","0.1.20","0.1.21","0.2.0","0.2.1","0.2.2","0.3.0","0.3.1","0.3.2","0.3.3","0.3.4","0.3.5","0.3.6","0.3.7","0.3.8","0.3.9","0.3.10","0.3.11","0.3.12","0.3.13","0.3.14","0.3.15","0.3.16","0.3.17","0.3.18","0.3.19","0.3.20","0.3.21","0.3.22","0.3.23","0.3.24") else ())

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
    return ''.join(rows).encode()

def verify(directory, version):
    if (directory/'MODS.txt').read_bytes()!=catalog(directory,version):
        raise ValueError('Incorrect mod index')
    names = assets(version)
    if version in ("0.3.0","0.3.1","0.3.2","0.3.3","0.3.4","0.3.5","0.3.6","0.3.7","0.3.8","0.3.9","0.3.10","0.3.11","0.3.12","0.3.13","0.3.14","0.3.15","0.3.16","0.3.17","0.3.18","0.3.19","0.3.20","0.3.21","0.3.22","0.3.23","0.3.24") and (directory/'SUA-RPG.zip').exists():
        names=(*names,'SUA-RPG.zip')
    # Only the signed-off 0.3.21 hotfix has different embedded launchers.
    legacy_hotfix = (version=='0.3.21' and hashlib.sha256((directory/'SHA256.txt').read_bytes()).hexdigest() in (
                      '1f515e147c5432b1cccb49a8d1074e9b47ca761860ddcd96740bcb4bcf4199cd',
                      'f05e9b89e5278a89b0f631b385a6a943f9de35ea84fe6fe6ed42ba73173925e3'))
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
            if not legacy_hotfix and z.read(prefix+BATS[i])!=(directory/BATS[i]).read_bytes():
                raise ValueError('Pack mismatch: '+names[i])
        if modern:
            with ZipFile(directory/('Smart-Server.zip' if i else 'Smart-Client.zip')) as smart:
                if smart.read(prefix+BATS[i])!=(directory/BATS[i]).read_bytes():
                    raise ValueError('Smart launcher mismatch: '+BATS[i])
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
