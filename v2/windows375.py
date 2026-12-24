"""Exercise both standalone BATs from an unrelated Downloads folder on Windows."""
from pathlib import Path
import subprocess
import tempfile
import zipfile
from updater import bootstrap

with tempfile.TemporaryDirectory() as tmp:
    base = Path(tmp)/'Downloads & Games'
    base.mkdir()
    import os
    previous = Path.cwd()
    os.chdir(base)
    try:
        bootstrap()
        for side in ['CLIENT','SERVER']:
            for i in range(2):
                root = base/f'{side} pack {i}'
                game = root/'Server' if side=='SERVER' else root
                (game/'mods').mkdir(parents=True)
                if side=='CLIENT': (root/'DANH-SACH-MOD.tsv').touch()
                if side=='SERVER':
                    (root/'CHAY-SERVER.bat').touch()
                with zipfile.ZipFile(game/'mods/Isekai-3.7.2.jar','w') as z:
                    z.writestr('META-INF/mods.toml','modId="isekai"\nversion="3.7.2"')
            result = subprocess.run(['cmd.exe','/d','/c',f'CAP-NHAT-{side}.bat'],
                input=b'1\r\n\r\nX\r\n',stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=150)
            print(result.stdout)
            assert result.returncode==0 and b'Ban moi nhat:' in result.stdout
            for i in range(2):
                assert f'{side} pack {i}'.encode() in result.stdout
                assert f'{"CLIENT" if side=="SERVER" else "SERVER"} pack {i}'.encode() not in result.stdout
    finally:
        os.chdir(previous)

# Use the real replacement code with a local distribution fixture. The new
# launcher still talks to GitHub, and must not attempt another replacement.
import hashlib
import base64
from updater import launcher, compile_updater
repo = Path(__file__).resolve().parents[1]
source = (repo/'v2/Update.java').read_text(encoding='utf-8')
source = source[:source.index(' static String latestTag')] + '''
 static String latestTag(){return "v0.1.13";}
 static String manifest(String dir)throws Exception{return Files.readString(Path.of("manifest"));}
 static void fetchBat(String url,Path dest)throws Exception{
   Files.copy(Path.of("candidate"),dest,StandardCopyOption.REPLACE_EXISTING);
 }
''' + source[source.index(' static String expectedBat'):source.index(' static void fetchBat')] + source[source.index(' static Runtime.Version launcherVersion'):]
real=compile_updater()
with tempfile.TemporaryDirectory() as tmp:
    folder=Path(tmp)/'Desktop & Test'
    folder.mkdir()
    (folder/'Update.java').write_text(source,encoding='utf-8')
    subprocess.run(['java','-jar',str(repo/'work/ecj.jar'),'-17','-encoding','UTF-8','-proc:none','Update.java'],cwd=folder,check=True)
    old=base64.b64encode((folder/'Update.class').read_bytes())
    import io
    subprocess.run(['java','-jar',str(repo/'work/ecj.jar'),'-17','-encoding','UTF-8','-proc:none','Update.java',str(repo/'v2/Pair.java'),'-d','.'],cwd=folder,check=True)
    buf=io.BytesIO()
    with zipfile.ZipFile(buf,'w') as z:
        for name in ('Pair.class','Update.class'):z.write(folder/name,name)
    both=launcher('both',base64.b64encode(buf.getvalue())).replace(b'Update.class',b'pair.jar').replace(b'"%UD%" Update both',b'"%UD%\\pair.jar" Pair')
    for side in ('client','server','both'):
        bat=folder/f'My {side}.bat'
        original=both if side=="both" else launcher(side,old)
        bat.write_bytes(original)
        def run(candidate, digest=None):
            (folder/'candidate').write_bytes(candidate)
            digest=digest or hashlib.sha256(candidate).hexdigest()
            pack='Isekai-0.1.13-Server.zip' if side=='server' else 'ISEKAI-0.1.13-Client.mrpack'
            if side=='both':pack+=f'\n{digest}  Isekai-0.1.13-Server.zip'
            (folder/'manifest').write_text(f'{digest}  CAP-NHAT-{side.upper()}.bat\n{digest}  {pack}\n')
            result=subprocess.run(['cmd.exe','/d','/c',bat.name],cwd=folder,input=b'\r\n\r\nX\r\n',
                stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=150)
            print(result.stdout)
            return result
        assert run(original).returncode==0 and not list(folder.glob(bat.name+'*.bak'))
        assert b'Sai SHA-256 cua BAT' in run(original,'0'*64).stdout and bat.read_bytes()==original
        assert b'Sai loai BAT' in run(launcher('server' if side=='client' else 'client',real)).stdout and bat.read_bytes()==original
        result=run(f'@echo off\r\n::ISEKAI {side} 4.3\r\nexit /b 1\r\n'.encode())
        assert b'Da khoi phuc BAT cu' in result.stdout and bat.read_bytes()==original
        assert b'Giu Updater 4.3' in run(original.replace(b'4.3',b'3.0')).stdout
        (folder/'candidate').unlink()
        (folder/'manifest').write_text((folder/'manifest').read_text().replace(hashlib.sha256(original.replace(b'4.3',b'3.0')).hexdigest(),'0'*64))
        failed=subprocess.run(['cmd.exe','/d','/c',bat.name],cwd=folder,input=b'X\r\n',stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=150)
        print('interrupted download',side,failed.returncode,failed.stdout)
        assert failed.stdout.count(b'Thu lai ket noi')==2 and b'Cap nhat that bai' in failed.stdout and bat.read_bytes()==original
        new=original+b':: next build\r\n'
        result=run(new)
        assert result.returncode==0 and result.stdout.count(b'ISEKAI Smart Updater')==2
        assert b'Dang tim ISEKAI' in result.stdout and bat.read_bytes()==new
        assert any(p.read_bytes()==original for p in (Path.home()/'.isekai/backups'/side).glob('updater-*.bak'))
