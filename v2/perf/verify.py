"""Exercise actual warning code against the published source, in one JVM."""
from pathlib import Path
import sys,subprocess,tempfile
src=Path('v2/hud')
base=Path(sys.argv[1])
def strip(p):
 return p.read_text().replace('package vn.isekai;','').replace('import java.util.*;','').replace('import java.math.BigInteger;','')
legacy=strip(base/'PactBossFxPlan.java').replace('PactBossFxPlan','LegacyPlan')
candidate=strip(src/'PactBossFxPlan.java')
cached='class WarningGrid' in candidate
program="""import java.util.*;import java.math.BigInteger;
class Verify {
 static volatile int sink;
 static void run(boolean base,boolean moving){
 var bean=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
 long id=Thread.currentThread().getId(),b=bean.getThreadAllocatedBytes(id),t=System.nanoTime();
 int hash=1;
 for(int round=0;round<12;round++)for(int k=0;k<4;k++)for(int m=0;m<(k==0?10:k==3?12:14);m++){
 var s=BossFxPlanCheck.scene(k,m,0,500);
 var a=LegacyPlan.decode(PactBossFxPlan.encode(s));
 GRID
 for(int i=0;i<15;i++){
 double x=moving?i*1.7-12:3+i*.01,z=moving?Math.sin(i)*8:4-i*.02;
 hash=31*hash+(base?LegacyPlan.warning(a,x,z):WARNING).hashCode();
 }}
 sink=hash;long ns=System.nanoTime()-t,bytes=bean.getThreadAllocatedBytes(id)-b;
 System.out.println("baseline="+base+" moving="+moving+" timeUs="+ns/1000+" bytes="+bytes+" hash="+hash);
 }
 public static void main(String[] args){
 BossFxPlanCheck.main(args);
 for(int k=0;k<4;k++)for(int m=0;m<(k==0?10:k==3?12:14);m++){
 var s=BossFxPlanCheck.scene(k,m,0,500);var a=LegacyPlan.decode(PactBossFxPlan.encode(s));
 GRID
 for(int i=0;i<128;i++){
 double x=i<10?i*.01:i-60.5,z=i<10?0:Math.sin(i)*46;
 var l=LegacyPlan.warning(a,x,z);var r=WARNING;
 if(!l.toString().equals(r.toString()))throw new AssertionError("warning mismatch "+k+"/"+m+"/"+i);
 }}
 for(int j=0;j<3;j++)for(boolean moving:new boolean[]{false,true}){run(true,moving);run(false,moving);}
 }
}
""".replace('GRID','var grid=new PactBossFxPlan.WarningGrid(s);' if cached else '').replace('WARNING','grid.at(x,z)' if cached else 'PactBossFxPlan.warning(s,x,z)')
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'Verify.java'
 p.write_text(program+strip(src/'PactClientFxBudget.java')+legacy+candidate+strip(src/'TowerProfiles.java')+strip(Path('v2/tests/BossFxPlanCheck.java')))
 subprocess.run(['java','-Xmx384m',str(p)],check=True)
f=(src/'PactBossFocus.java').read_text().split('double tx=p.')[1].split('static boolean valid')[0]
print('Line-of-sight call sites per pursuit:',f.count('boss.m_142582_(p)'))
assert f.count('boss.m_142582_(p)')==1 and cached
