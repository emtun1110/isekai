"""Windows test with only release transport replaced by local files."""
from pathlib import Path
import subprocess as sp, hashlib, tempfile, sys
root=Path.cwd()
with tempfile.TemporaryDirectory() as t:
    d=Path(t)/'Downloads & Games'
    d.mkdir()
    for version in ('41','43'):
        src=root/('baseline/v2' if version=='41' else 'v2')
        dest=d/version
        dest.mkdir()
        code=(src/'Update.java').read_text(encoding='utf8')
        code=code[:code.index(' static String latestTag')] + '''
 static String latestTag(){return "v0.3.21";}
 static String manifest(String dir)throws Exception{return Files.readString(Path.of("manifest"));}
 static void fetchBat(String url,Path dest)throws Exception{
  Files.copy(Path.of("candidate"),dest,StandardCopyOption.REPLACE_EXISTING);
 }
''' + code[code.index(' static String expectedBat'):code.index(' static void fetchBat')] + code[code.index(' static boolean replaceBat' if version=='41' else ' static Runtime.Version launcherVersion'):]
        (dest/'Update.java').write_text(code,encoding='utf8')
        sp.run(['javac','-encoding','UTF-8','-d',dest,dest/'Update.java',src/'Pair.java'],check=True)
        sp.run(['jar','cf',dest/'pair.jar','-C',dest,'Update.class','-C',dest,'Pair.class'],check=True)
    import base64
    for side in ('CLIENT','SERVER','BOTH'):
        name='CAP-NHAT-'+side+'.bat'
        def fixture(v):
            launcher=(root/('current' if v=='41' else 'out')/name).read_bytes()
            assert b'::DATA ' in launcher
            data=base64.b64encode((d/v/('pair.jar' if side=='BOTH' else 'Update.class')).read_bytes())
            return launcher.split(b'\r\n::DATA ')[0]+b'\r\n'+b''.join(b'::DATA '+data[i:i+120]+b'\r\n' for i in range(0,len(data),120))
        old,new=fixture('41'),fixture('43')
        bat=d/name
        bat.write_bytes(old)
        def run(data):
            (d/'candidate').write_bytes(data)
            (d/'manifest').write_text(''.join(hashlib.sha256(data).hexdigest()+'  '+n+'\n' for n in [name,'ISEKAI-0.3.21-Client.mrpack','Isekai-0.3.21-Server.zip']))
            r=sp.run(['cmd.exe','/d','/c',name],input=b'X\r\n'*6,cwd=d,stdout=sp.PIPE,stderr=sp.STDOUT,timeout=150)
            print(side,r.returncode,r.stdout)
            return r
        fail=run(('@echo off\r\n::ISEKAI '+side.lower()+' 4.3\r\nexit /b 1\r\n').encode())
        assert b'Da khoi phuc BAT cu' in fail.stdout and bat.read_bytes()==old
        r=run(new)
        assert bat.read_bytes()==new and b'Da khoi phuc BAT cu' not in r.stdout
        assert any(p.read_bytes()==old for p in (Path.home()/'.isekai/backups'/side.lower()).glob('*.bak'))
        assert not list(d.glob('*.tmp'))
        print('PASS 4.1 to 4.3',side)
