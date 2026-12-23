"""Check original launchers, their in-place replacement, and a second invocation."""
from pathlib import Path
from zipfile import ZipFile
from release_assets import verify, assets
import hashlib, subprocess, tempfile, sys, time

def run(path, data):
    result=subprocess.run(['cmd.exe','/d','/c',path.name],cwd=path.parent,
                          input=data,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=480)
    print(result.stdout[-2300:],flush=True)
    return result.stdout

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

side,previous,current=sys.argv[1:4]
both=side=='BOTH'
name='CAP-NHAT-'+side+'.bat'
with tempfile.TemporaryDirectory() as d:
    folder=Path(d)/'Desktop & Test'
    folder.mkdir()
    old,new=folder/previous,folder/current
    for version in (previous,current):
        subprocess.run(['gh','release','download','v'+version,'-D',str(folder/version)],check=True)
    verify(new,current)
    for line in (old/'SHA256.txt').read_text().splitlines():
        digest,filename=line.split()
        assert sha(old/filename)==digest
    if both and previous=='3.8.0':
        subprocess.run(['gh','release','download','v3.7.9','-p',name,'-D',str(old)],check=True)
        assert sha(old/name)=='092629978416b55006e9ee68eeecb03db1e48197d7f6aee701a7b5ebc3294e69'
    bat=folder/f'My {side}.bat'
    bat.write_bytes(((old if current in ('0.0.4','0.0.5','0.0.6','0.0.7','0.0.8','0.1.2','0.1.3','0.1.4','0.1.5','0.1.6','0.1.7','0.1.8','0.1.9','0.1.10','0.1.11','0.1.12','0.1.13','0.1.14','0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13') else new)/name).read_bytes())
    if len(sys.argv)==5:
        bat.write_bytes(Path(sys.argv[4]).read_bytes())
        (new/name).write_bytes(bat.read_bytes())
    if current=='0.1.15':assert sha(old/name)==sha(new/name)
    if current in ('0.1.16','0.1.17'):assert sha(old/name)!=sha(new/name)
    saves=[]
    for i,label in enumerate(('CLIENT','SERVER')):
        if not both and label!=side: continue
        root=folder/label
        with ZipFile(old/assets(previous)[i]) as z:z.extractall(root)
        game=root/('Server' if i else 'overrides')
        save=game/('world/playerdata/test.dat' if i else 'saves/World/level.dat')
        save.parent.mkdir(parents=True,exist_ok=True)
        save.write_bytes(b'keep')
        saves.append((game,save))
        if i and current in ('0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13'):
            (game/'giftcode.txt').write_bytes(b'OLD=10xu')
            with ZipFile(game/'mods/Giftcode-1.0.0.jar','w') as addon:
                addon.writestr('META-INF/mods.toml','[[mods]]\nmodId="isekaicode"\nversion="1.0.0"')

    for _ in range(3):
        log=run(bat,(b'1\r\n'*len(saves))+b'Y\r\nX\r\n')
        if bat.read_bytes()==(new/name).read_bytes() and all((g/f'mods/Isekai-{current}.jar').exists() for g,_ in saves):break
        time.sleep(10)
    assert bat.read_bytes()==(new/name).read_bytes()
    history=Path.home()/'.isekai/backups'/side.lower()
    if current in ('3.8.2','3.8.3','0.1.2','0.1.13'):assert sha(old/name)!=sha(new/name)
    if current in ('0.1.3','0.1.4','0.1.5','0.1.6','0.1.7','0.1.8','0.1.9','0.1.10','0.1.11','0.1.12'):assert sha(old/name)==sha(new/name)
    if (not current.startswith('0.') or current in ('0.1.2','0.1.13','0.1.14','0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13')) and sha(old/name)!=sha(new/name):
        assert any(sha(p)==sha(old/name) for p in history.glob('updater-*.bak'))
    before=set(history.glob('*.bak'))
    log=run(bat,b'X\r\n')
    assert (b'OK - Client + Server' if both else b'Da la ban moi nhat') in log
    assert before==set(history.glob('*.bak')) and bat.read_bytes()==(new/name).read_bytes()
    for game,save in saves:
        assert save.read_bytes()==b'keep'
        assert (game/f'mods/Isekai-{current}.jar').exists()
        assert not (game/f'mods/Isekai-{previous}.jar').exists()
        if current in ('0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13') and game.name=='Server':
            assert (game/'giftcode.txt').read_bytes()==b'OLD=10xu'
            assert not (game/'mods/Giftcode-1.0.0.jar').exists()
            assert list(game.parent.glob('ISEKAI-backup-*/Server/mods/Giftcode-1.0.0.jar'))
            print(side,'GIFTCODE MIGRATION PASS')
    damaged=[]
    for game,_ in saves:
        victim=next(f for f in (game/'mods').glob('*.jar') if not f.name.lower().startswith('isekai-'))
        damaged.append((victim,sha(victim)))
        if len(damaged)==1: victim.unlink()
        else: victim.write_bytes(b'broken')
    log=run(bat,b'X\r\n')
    assert b'Thieu hoac hong' in log and all(sha(p)==digest for p,digest in damaged)
    assert all(save.read_bytes()==b'keep' for _,save in saves)
    print(side,'REPAIR PASS')
    print(side,'SELF UPDATE + GAME + SECOND RUN PASS')
    if current in ('0.0.1','0.0.2','0.0.3','0.0.4','0.0.5','0.0.6','0.0.7','0.0.8','0.1.2','0.1.3','0.1.4','0.1.5','0.1.6','0.1.7','0.1.8','0.1.9','0.1.10','0.1.11','0.1.12','0.1.13','0.1.14','0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13'):
        for game,save in saves:
            if game.name=='Server':
                start=game.parent/'CHAY-SERVER.bat'
                expected=sha(start)
                start.write_bytes(b'')
            else:
                extra=game/'mods/legacy.jar'
                with ZipFile(old/assets(previous)[0]) as z:
                    extra.write_bytes(z.read(f'overrides/mods/Isekai-{previous}.jar'))
        log=run(bat,b'X\r\n')
        if side!='CLIENT':
            assert b'CHAY-SERVER.bat' in log and sha(start)==expected
        if side!='SERVER':
            assert b'Trung mod: legacy.jar' in log and not extra.exists()
            assert list(extra.parents[1].glob('ISEKAI-backup-*/mods/legacy.jar'))
        assert all(save.read_bytes()==b'keep' for _,save in saves)
        print(side,'LAUNCHER / OLD MOD REPAIR PASS')

    if current in ('0.1.13','0.1.14','0.1.15','0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13') and side!='CLIENT':
        server=next(g for g,_ in saves if g.name=='Server')
        if current in ('0.1.16','0.1.17','0.1.18','0.1.19','0.1.20','0.1.21','0.2.0','0.2.1','0.2.2','0.3.0','0.3.1','0.3.2','0.3.3','0.3.4','0.3.5','0.3.6','0.3.7','0.3.8','0.3.9','0.3.10','0.3.11','0.3.12','0.3.13'):
            extra=server/'mods/renamed-old-addon.jar'
            with ZipFile(extra,'w') as addon:
                addon.writestr('META-INF/mods.toml','[[mods]]\nmodId="isekaicode"\nversion="1.0.0"')
            log=run(bat,b'X\r\n')
            assert b'Giftcode da tich hop' in log and not extra.exists()
            assert list(server.parent.glob('ISEKAI-backup-*/Server/mods/renamed-old-addon.jar'))
            assert (server/'giftcode.txt').read_bytes()==b'OLD=10xu'
            print(side,'OLD ADDON REPAIR PASS')
        if current=='0.1.17':
            gift=server/'giftcode.txt'
            gift.rename(server/'test-original.txt')
            run(bat,b'X\r\n')
            assert gift.read_text().startswith('#') and '=' not in gift.read_text()
            gift.write_bytes((server/'test-original.txt').read_bytes())
            print(side,'GIFT FILE CREATE PASS')
        for helper in (server/'SHA256.txt',server/'backup/Backup.class'):
            digest=sha(helper)
            helper.unlink()
            log=run(bat,b'X\r\n')
            assert b'Thieu hoac hong' in log and sha(helper)==digest
            assert all(save.read_bytes()==b'keep' for _,save in saves)
        print(side,'SUPPORT REPAIR PASS')
    if len(sys.argv)==5:
        for game,_ in saves:
            root=game.parent if game.name=='Server' else game
            assert len(list(root.glob('ISEKAI-backup-*')))==1
        print(side,'ROTATION PASS')
