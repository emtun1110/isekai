from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import subprocess

root=Path(__file__).resolve().parents[2]
v=root/'v2'
with TemporaryDirectory() as tmp:
 d=Path(tmp)
 store=(v/'hud/PactStore.java').read_text()
 def span(a,b):return store[store.index(a):store.index(b,store.index(a))]
 pure='package vn.isekai;\n'+span('final class PactStore',' static int remaining(net.')+span(' static int total(',' static int buy(')+'''
 public static void main(String[] args){
  for(int i=0;i<goods.length;i++)for(int q=1;q<=64;q++){
   Good g=goods[i];int rate=g.cap()>0||g.ticket()?100:q>=20?90:q>=5?95:100;
   int old=(g.price()*q*rate+99)/100;
   assert total(i,q)>0&&total(i,q)>=total(i,q-1);
   assert q==19?total(i,q)<=old:total(i,q)==old;
  }
  System.out.println("Shop PASS "+goods.length*64);
 }
}
'''
 (d/'PactStore.java').write_text(pure)
 subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-encoding','UTF-8','-source','17','-target','17','-d',d,d/'PactStore.java',*[v/(n+'.java') for n in ['Update','RepairRpg','Launcher','Sky','Pair']]],check=True)
 subprocess.run(['java','-ea','-cp',d,'vn.isekai.PactStore'],check=True)
 version='0.3.32'
 cfg=b'[player]\nmaxLevel = 500\n'
 with ZipFile(d/'SUA-RPG.jar','w') as z:
  z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nMain-Class: RepairRpg\n\n')
  z.writestr('player.toml',cfg)
  for p in d.glob('*.class'):z.write(p,p.name)
 with ZipFile(d/'SUA-RPG.zip','w') as z:z.write(d/'SUA-RPG.jar','SUA-RPG.jar')
 with ZipFile(d/f'Isekai-{version}-Server.zip','w') as z:
  z.writestr('Server/config/rpgleveling/player.toml',cfg)
  z.writestr('CHAY-SERVER.bat','')
  z.writestr('Server/mods/Isekai-'+version+'.jar','')
 import sys
 subprocess.run([sys.executable,v/'tests/offline-rpg.py',d,version],check=True)
