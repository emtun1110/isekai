from pathlib import Path
import subprocess,tempfile
s=Path('v2/hud038/src/Royal.java').read_text()
with tempfile.TemporaryDirectory() as d:
 f=Path(d)/'Parse.java'
 f.write_text('''class Parse{
 static class PactWire {static volatile String[] profile={"A • Kiếm sĩ Lv 15 • HP 5 • MP 10/10"};}
 '''+s[s.index(' static String at('):s.index(' static int num(')]+'''
 static volatile int sink;
 public static void main(String[] a){
 var b=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
 for(int j=0;j<4;j++){
 long id=Thread.currentThread().getId(),start=b.getThreadAllocatedBytes(id),t=System.nanoTime();
 int hash=0;
 for(int i=0;i<100000;i++){
 if(i%120==0)PactWire.profile=new String[]{i+" • Kiếm sĩ Lv 15 • HP 5 • MP 10/10"};
 hash+=job().length()+field(3).length()+field(0).length();}
 sink=hash;long elapsed=System.nanoTime()-t,alloc=b.getThreadAllocatedBytes(id)-start;
 System.out.println("hash="+hash+" ns="+elapsed+" bytes="+alloc);}
 }}
''')
 subprocess.run(['java','-Xmx192m',str(f)],check=True)
